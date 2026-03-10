package streams.examples.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class EntityMapper implements Serializable {

  private final String entityName;
  private final Map<String, String> fieldMappings;

  @JsonCreator
  public EntityMapper(
      @JsonProperty("entityName") String entityName,
      @JsonProperty("fieldMappings") Map<String, String> fieldMappings) {
    this.entityName = entityName;
    this.fieldMappings = fieldMappings;
  }

  @SuppressWarnings({"checkstyle:AbbreviationAsWordInName", "checkstyle:LocalVariableName"})
  public static void main(String[] args) throws JsonProcessingException {
    TypeReference<List<EntityMapper>> LIST_TYPE = new TypeReference<>() {
    };
    Map<String, String> fieldMappings = new HashMap<>();
    fieldMappings.put("ID_IND", "id");

    List<EntityMapper> myList = List.of(
        new EntityMapper(
            "address",
            fieldMappings
        )
    );

    ObjectMapper objectMapper = new ObjectMapper();
    String stringyFy = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(myList);
    System.out.println(stringyFy);

    List<EntityMapper> newJsonFile = objectMapper.readValue(stringyFy, LIST_TYPE);
    System.out.println(newJsonFile.equals(myList));
  }

  public String getEntityName() {
    return entityName;
  }

  public Map<String, String> getFieldMappings() {
    return fieldMappings;
  }

  @Override
  public boolean equals(Object o) {
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    EntityMapper mapper = (EntityMapper) o;
    return Objects.equals(entityName, mapper.entityName) && Objects.equals(fieldMappings, mapper.fieldMappings);
  }

  @Override
  public int hashCode() {
    return Objects.hash(entityName, fieldMappings);
  }
}
