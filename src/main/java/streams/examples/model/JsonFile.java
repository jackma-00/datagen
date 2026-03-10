package streams.examples.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import java.io.Serializable;
import java.util.Map;
import java.util.Objects;

public class JsonFile implements Serializable {
  private final Map<String, Entity> entities;

  @JsonCreator
  public JsonFile(Map<String, Entity> entities) {
    this.entities = entities;
  }

  @JsonValue
  public Map<String, Entity> getEntities() {
    return entities;
  }

  @Override
  public boolean equals(Object o) {
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    JsonFile jsonFile = (JsonFile) o;
    return Objects.equals(entities, jsonFile.entities);
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(entities);
  }
}
