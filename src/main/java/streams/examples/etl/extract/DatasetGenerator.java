package streams.examples.etl.extract;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.javafaker.Faker;
import com.github.javafaker.service.FakeValuesService;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import org.apache.spark.api.java.function.MapPartitionsFunction;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.RowFactory;
import org.apache.spark.sql.SparkSession;
import org.apache.spark.sql.catalyst.encoders.RowEncoder;
import org.apache.spark.sql.types.DataType;
import org.apache.spark.sql.types.StructType;
import streams.examples.model.Entity;
import streams.examples.model.Field;
import streams.examples.model.JsonFile;
import streams.examples.model.MedianStringLengthDistribution;
import streams.examples.model.ProbabilityDistribution;
import streams.examples.model.Source;
import streams.examples.tools.FakerValueGenerator;
import streams.examples.tools.MutableRandomService;

public class DatasetGenerator {

  public static final int FIXED_CUSTOMER_ID_LENGTH = 16;
  public static final String CUSTOMER_ID_FIELD_NAME = "CUSTOMER_ID";
  private static final Locale FAKER_LOCALE = Locale.ITALIAN;

  private final ObjectMapper objectMapper;
  private final String schemaBasePathPattern;
  private final JsonFile probabilityData;

  public DatasetGenerator(String probabilityFilePath, String schemaBasePathPattern) throws IOException {
    this.objectMapper = new ObjectMapper();
    this.schemaBasePathPattern = schemaBasePathPattern;
    this.probabilityData = loadProbabilityFile(probabilityFilePath);
  }

  // --- Source generation (public API) ---

  private static Iterator<Row> mapPartitionToRows(Iterator<Long> partition, List<Field> entityFields) {
    MutableRandomService randomService = new MutableRandomService(new Random());
    Faker faker = new Faker(new FakeValuesService(FAKER_LOCALE, randomService), randomService);
    return StreamSupport.stream(
            Spliterators.spliteratorUnknownSize(partition, Spliterator.ORDERED), false)
        .map(id -> buildRow(faker, randomService, id, entityFields))
        .iterator();
  }

  private static Row buildRow(Faker faker, MutableRandomService rndService, Long id, List<Field> entityFields) {
    rndService.setRandom(new Random(id));
    double r = faker.random().nextDouble();

    Object[] values = new Object[entityFields.size()];
    for (int i = 0; i < entityFields.size(); i++) {
      values[i] = resolveFieldValue(faker, id, entityFields.get(i), r);
    }
    return RowFactory.create(values);
  }

  private static Object resolveFieldValue(Faker faker, Long id, Field field, double r) {
    if (CUSTOMER_ID_FIELD_NAME.equals(field.getName())) {
      return String.format("%0" + FIXED_CUSTOMER_ID_LENGTH + "d", id);
    }

    ProbabilityDistribution distribution = field.getProbabilityDistribution();
    if (distribution instanceof MedianStringLengthDistribution) {
      return resolveMedianLengthFieldValue(faker, id, (MedianStringLengthDistribution) distribution);
    }

    return field.generateSample(r).getValue();
  }

  private static Object resolveMedianLengthFieldValue(Faker faker, Long id,
                                                      MedianStringLengthDistribution distribution) {
    String category = distribution.getInferredColumnCategory();
    int length = (int) Math.round(distribution.getAverageLength());

    Object value = FakerValueGenerator.generateValueByCategory(category, faker, length, id, FIXED_CUSTOMER_ID_LENGTH);
    if (value != null) {
      return value;
    }
    return faker.lorem().characters(length, true);
  }

  public List<Source> generateNdgBasedSources(SparkSession spark, List<Entity> customerIdBasedEntities,
                                              long startIdx, long endIdx) throws IOException {
    return generateSourcesForEntities(spark, customerIdBasedEntities, startIdx, endIdx);
  }

  public Source generateSourceForEntity(SparkSession spark, Entity entity, long startIdx, long endIdx)
      throws IOException {
    List<Source> sources = generateSourcesForEntities(spark, List.of(entity), startIdx, endIdx);
    return sources.get(0);
  }

  // --- Entity accessors (single responsibility: filter by role) ---

  public Source generateCustomerSource(SparkSession spark, Entity customerEntity, long startIdx, long endIdx)
      throws IOException {
    return generateSourceForEntity(spark, customerEntity, startIdx, endIdx);
  }

  public List<Entity> getNdgBasedEntities() {
    return probabilityData.getEntities().values().stream()
        .filter(Predicate.not(Entity::isCustomer))
        .collect(Collectors.toList());
  }

  public Entity getCustomerEntity() {
    return getEntityBy(Entity::isCustomer, "customer");
  }

  // --- Core generation ---

  private Entity getEntityBy(Predicate<Entity> predicate, String roleName) {
    return probabilityData.getEntities().values().stream()
        .filter(predicate)
        .findFirst()
        .orElseThrow(() -> new IllegalStateException(
            "No " + roleName + " entity found in probability file"));
  }

  private List<Source> generateSourcesForEntities(SparkSession spark, List<Entity> entities,
                                                  long startIdx, long endIdx) throws IOException {
    List<Source> sources = new ArrayList<>();
    for (Entity entity : entities) {
      StructType schema = loadSchemaForEntity(entity);
      Dataset<Row> dataset = spark.range(startIdx, endIdx)
          .mapPartitions(
              (MapPartitionsFunction<Long, Row>) partition ->
                  mapPartitionToRows(partition, entity.getFields()),
              RowEncoder.apply(schema));

      sources.add(new Source(entity.getName(), dataset));
    }
    return sources;
  }

  private StructType loadSchemaForEntity(Entity entity) throws IOException {
    String schemaPath = String.format(schemaBasePathPattern, entity.getName());
    return (StructType) DataType.fromJson(Files.readString(Paths.get(schemaPath)));
  }

  private JsonFile loadProbabilityFile(String path) throws IOException {
    String jsonString = objectMapper.readTree(new File(path)).toString();
    return objectMapper.readValue(jsonString, JsonFile.class);
  }
}
