package streams.examples.tools;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import streams.examples.model.DecimalFieldValue;
import streams.examples.model.Entity;
import streams.examples.model.Field;
import streams.examples.model.FieldValue;
import streams.examples.model.HistogramDistribution;
import streams.examples.model.JsonFile;
import streams.examples.model.MedianStringLengthDistribution;
import streams.examples.model.StringFieldValue;
import streams.examples.model.UniformDistribution;

public class JsonMapper {
  public static void main(String[] args) throws JsonProcessingException {

    FieldValue<BigDecimal> valueA = new DecimalFieldValue(new BigDecimal(1));
    FieldValue<BigDecimal> valueB = new DecimalFieldValue(new BigDecimal(0));

    double probA = 0.9;
    double probB = 0.1;
    double total = probA + probB;

    TreeMap<Double, FieldValue<?>> map = new TreeMap<>();
    map.put(probA / total, valueA); // 0.9
    map.put(probA + probB / total, valueB); // 1.0

    JsonFile jsonFile = new JsonFile(
        Map.of(
            "customer",
            new Entity(
                List.of(
                    new Field(
                        "bank",
                        "decimal(5,0)",
                        3,
                        new HistogramDistribution(map),
                        new DecimalFieldValue(new BigDecimal(1))
                    ),
                    new Field(
                        "codice",
                        "decimal",
                        1000,
                        new UniformDistribution(5.0, 1.0),
                        new DecimalFieldValue(new BigDecimal(5))
                    ),
                    new Field(
                        "nome",
                        "string",
                        20000,
                        new MedianStringLengthDistribution("HOLDER_NAME_A", 10.0),
                        new StringFieldValue("sampleName")
                    )
                ),
                "EGAAAQL",
                "customer",
                true
            )
        )
    );

    ObjectMapper objectMapper = new ObjectMapper();
    String stringyFy = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(jsonFile);
    System.out.println(stringyFy);

    JsonFile newJsonFile = objectMapper.readValue(stringyFy, JsonFile.class);
    System.out.println(newJsonFile.equals(jsonFile));

    System.out.println(newJsonFile.getEntities().get("customer").getFields().get(0).generateSample(1.0).getValue());
    System.out.println(newJsonFile.getEntities().get("customer").getFields().get(1).generateSample(0.5).getValue());
    System.out.println(newJsonFile.getEntities().get("customer").getFields().get(2).generateSample(0.5).getValue());

  }
}
