package streams.examples.tools;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import java.util.TreeMap;
import streams.examples.model.DecimalFieldValue;
import streams.examples.model.Entity;
import streams.examples.model.Field;
import streams.examples.model.FieldValue;
import streams.examples.model.HistogramDistribution;
import streams.examples.model.JsonFile;
import streams.examples.model.MedianStringLengthDistribution;
import streams.examples.model.ProbabilityDistribution;
import streams.examples.model.StringFieldValue;
import streams.examples.model.UniformDistribution;

/**
 * Retrieves statistical metadata from database tables and builds entity/field descriptors
 * with probability distributions for data generation.
 */
public class StatisticalInfoRetriever {

  /**
   * Default output path for probability distribution JSON (overridable via config).
   */
  static Path srcBase = Paths.get("src", "main/resources").toAbsolutePath();
  public static final String DEFAULT_OUTPUT_PATH =
      srcBase.resolve("prob").resolve("prob-dist.json").toString();
  private static final String DECIMAL_TYPE = "DECIMAL";
  private static final String STRING_TYPE = "CHARACTER VARYING";
  private static final String SQL_DESCRIBE = "DESCRIBE %s;";
  private static final String SQL_CARDINALITY = "SELECT COUNT(DISTINCT %s) AS card FROM %s;";
  private static final String SQL_HISTOGRAM =
      "SELECT %s AS val, COUNT(*) * 1.0 / SUM(COUNT(*)) OVER () AS prob FROM %s GROUP BY %s;";
  private static final String SQL_NORMAL_DIST =
      "SELECT * " +
          "FROM table(%s.external_query('SELECT AVG(CAST(%s AS DOUBLE)) AS mean, " +
          "STDDEV(CAST(%s AS DOUBLE)) AS std_dev FROM %s'));";
  private static final String SQL_AVG_LENGTH = "SELECT AVG(LENGTH(TRIM(%s))) AS avg_length FROM %s;";
  private static final String RESULT_COLUMN_NAME = "COLUMN_NAME";
  private static final String RESULT_DATA_TYPE = "DATA_TYPE";
  private static final String RESULT_CARD = "card";
  private static final String RESULT_PROB = "prob";
  private static final String RESULT_VAL = "val";
  private static final String RESULT_AVG_LENGTH = "avg_length";
  private static final String RESULT_MEAN = "mean";
  private static final String RESULT_STD_DEV = "std_dev";
  private final StatisticalRetrieverConfig config;
  private final ObjectMapper objectMapper;

  public StatisticalInfoRetriever(StatisticalRetrieverConfig config) {
    this.config = Objects.requireNonNull(config, "config must not be null");
    this.objectMapper = new ObjectMapper();
  }

  public static void main(String[] args) throws SQLException, ClassNotFoundException, IOException {
    String username = System.getenv("DB_USERNAME");
    String password = System.getenv("DB_PASSWORD");
    if (username == null || password == null) {
      throw new IllegalStateException(
          "DB_USERNAME and DB_PASSWORD environment variables must be set");
    }
    String outputPath = args.length > 0 ? args[0] : DEFAULT_OUTPUT_PATH;

    StatisticalRetrieverConfig config = StatisticalRetrieverConfig.builder(username, password)
        .outputPath(outputPath)
        .build();

    StatisticalInfoRetriever retriever = new StatisticalInfoRetriever(config);
    retriever.retrieveAndWrite();

    JsonFile readBack = retriever.objectMapper.readValue(
        new File(config.getOutputPath()), JsonFile.class);
    System.out.println(retriever.objectMapper.writerWithDefaultPrettyPrinter()
        .writeValueAsString(readBack));
  }

  /**
   * Retrieves statistical info for all configured tables and returns a map of entity name to Entity.
   */
  public Map<String, Entity> retrieveAll() throws SQLException, ClassNotFoundException {
    Map<String, Entity> entities = new LinkedHashMap<>();
    Class.forName("com.dremio.jdbc.Driver");

    try (Connection conn = createConnection()) {
      List<String> tableNames = config.getTableNames();
      List<String> entityNames = config.getEntityNames();

      for (int i = 0; i < tableNames.size(); i++) {
        String tableName = tableNames.get(i);
        String entityName = entityNames.get(i);
        Entity entity = retrieveEntity(conn, tableName, entityName);
        entities.put(entityName, entity);
      }
    }
    return entities;
  }

  /**
   * Retrieves statistical info for one table and writes the result to the configured output path.
   * Convenience method for running the full pipeline (retrieve + write).
   */
  public void retrieveAndWrite() throws SQLException, ClassNotFoundException, IOException {
    Map<String, Entity> entities = retrieveAll();
    JsonFile jsonFile = new JsonFile(entities);
    File outputFile = new File(config.getOutputPath());
    objectMapper.writerWithDefaultPrettyPrinter().writeValue(outputFile, jsonFile);
  }

  private Connection createConnection() throws SQLException {
    Properties props = new Properties();
    props.setProperty("user", config.getUsername());
    props.setProperty("password", config.getPassword());
    props.setProperty("disableCertificateVerification", "true");
    props.setProperty("disableHostVerification", "false");
    props.setProperty("ssl", "true");
    props.setProperty("useSystemTrustStore", "true");
    return DriverManager.getConnection(config.getJdbcUrl(), props);
  }

  private Entity retrieveEntity(Connection conn, String tableName, String entityName) throws SQLException {
    String fullTableName = config.getDatabaseName() + "." + config.getSchemaName() + "." + tableName;
    String partialTableName = config.getSchemaName() + "." + tableName;

    System.out.println("\nGetting statistical properties for " + entityName + " ...");

    ColumnDescriptor columnDescriptor = getColumnDescriptor(conn, fullTableName);
    List<String> columnNames = columnDescriptor.getColumnNames();
    List<String> columnTypes = columnDescriptor.getColumnTypes();

    List<Field> fields = new ArrayList<>();
    for (int j = 0; j < columnNames.size(); j++) {
      String columnName = columnNames.get(j);
      String columnType = columnTypes.get(j);
      Field field = buildField(conn, fullTableName, partialTableName, columnName, columnType);
      fields.add(field);
    }

    return new Entity(
        fields,
        tableName,
        entityName,
        tableName.equals(config.getCustomerTableName())
    );
  }

  private Field buildField(Connection conn, String fullTableName, String partialTableName,
                           String columnName, String columnType) throws SQLException {
    String cardinalitySql = String.format(SQL_CARDINALITY, columnName, fullTableName);
    long cardinality = executeQuery(conn, cardinalitySql, rs -> {
      if (!rs.next()) {
        throw new SQLException("No row for cardinality");
      }
      return rs.getLong(RESULT_CARD);
    });

    ProbabilityDistribution distribution = resolveDistribution(
        conn, fullTableName, partialTableName, columnName, columnType, cardinality);

    return new Field(
        columnName,
        columnType,
        cardinality,
        distribution,
        distribution.pickRandom(0.0)
    );
  }

  private ProbabilityDistribution resolveDistribution(Connection conn, String fullTableName,
                                                      String partialTableName, String columnName,
                                                      String columnType, long cardinality) throws SQLException {
    int threshold = config.getCardinalityThreshold();

    if (cardinality <= threshold) {
      System.out.println("\t" + columnName + ": Calculating histogram distribution ...");
      String histogramSql = String.format(SQL_HISTOGRAM, columnName, fullTableName, columnName);
      TreeMap<Double, FieldValue<?>> treeMap = executeQuery(conn, histogramSql,
          rs -> buildHistogramTreeMap(rs, columnType));
      return new HistogramDistribution(treeMap);
    }

    if (DECIMAL_TYPE.equals(columnType)) {
      System.out.println("\t" + columnName + ": Calculating uniform distribution ...");
      String normalSql = String.format(SQL_NORMAL_DIST,
          config.getDatabaseName(), columnName, columnName, partialTableName);
      NormalStandard normal = executeQuery(conn, normalSql, this::mapResultSetToNormalStandard);
      return new UniformDistribution(normal.getMean(), normal.getStandardDeviation());
    }

    if (STRING_TYPE.equals(columnType)) {
      System.out.println("\t" + columnName + ": Saving median length string ...");
      String avgLengthSql = String.format(SQL_AVG_LENGTH, columnName, fullTableName);
      double avgLength = executeQuery(conn, avgLengthSql, rs -> {
        if (!rs.next()) {
          throw new SQLException("No row for avg_length");
        }
        BigDecimal val = rs.getBigDecimal(RESULT_AVG_LENGTH);
        return val != null ? val.doubleValue() : 0.0;
      });
      return new MedianStringLengthDistribution(columnName, avgLength);
    }

    // TIMESTAMP and other types: fallback to default length
    System.out.println("\t" + columnName + ": Unsupported type, using default length ...");
    return new MedianStringLengthDistribution(columnName, 5.0);
  }

  private NormalStandard mapResultSetToNormalStandard(ResultSet rs) throws SQLException {
    if (!rs.next()) {
      throw new SQLException("No row for mean/std_dev");
    }
    double mean = rs.getBigDecimal(RESULT_MEAN).doubleValue();
    double stdDev = rs.getBigDecimal(RESULT_STD_DEV).doubleValue();
    return new NormalStandard(mean, stdDev);
  }

  private TreeMap<Double, FieldValue<?>> buildHistogramTreeMap(ResultSet rs, String columnType) throws SQLException {
    TreeMap<Double, FieldValue<?>> treeMap = new TreeMap<>();
    List<Double> cumulativeSums = new ArrayList<>();
    List<FieldValue<?>> values = new ArrayList<>();
    double total = 0.0;

    while (rs.next()) {
      double prob = rs.getBigDecimal(RESULT_PROB).doubleValue();
      if (prob == 0.0) {
        continue;
      }

      if (DECIMAL_TYPE.equals(columnType)) {
        values.add(new DecimalFieldValue((BigDecimal) rs.getObject(RESULT_VAL)));
      } else if (STRING_TYPE.equals(columnType)) {
        values.add(new StringFieldValue(rs.getString(RESULT_VAL)));
      }
      total += prob;
      cumulativeSums.add(total);
    }

    for (int k = 0; k < values.size(); k++) {
      treeMap.put(cumulativeSums.get(k) / total, values.get(k));
    }
    return treeMap;
  }

  private ColumnDescriptor getColumnDescriptor(Connection conn, String fullTableName) throws SQLException {
    String sql = String.format(SQL_DESCRIBE, fullTableName);
    return executeQuery(conn, sql, rs -> {
      List<String> names = new ArrayList<>();
      List<String> types = new ArrayList<>();
      while (rs.next()) {
        names.add(rs.getString(RESULT_COLUMN_NAME));
        types.add(rs.getString(RESULT_DATA_TYPE));
      }
      return new ColumnDescriptor(names, types);
    });
  }

  private <T> T executeQuery(Connection conn, String sql, ResultSetMapper<T> mapper) throws SQLException {
    try (PreparedStatement stmt = conn.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {
      return mapper.map(rs);
    }
  }

  // --- Main entry point (e.g. for local/dev runs) ---

  @FunctionalInterface
  private interface ResultSetMapper<T> {
    T map(ResultSet rs) throws SQLException;
  }
}
