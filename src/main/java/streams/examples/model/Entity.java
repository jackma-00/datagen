package streams.examples.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;
import java.util.Objects;

public class Entity implements Serializable {
  private final List<Field> fields;
  private final String table;
  private final String name;
  private final boolean customer;

  @JsonCreator
  public Entity(
      @JsonProperty("fields") List<Field> fields,
      @JsonProperty("table") String table,
      @JsonProperty("name") String name,
      @JsonProperty("customer") boolean customer
  ) {
    this.fields = fields;
    this.table = table;
    this.name = name;
    this.customer = customer;
  }

  public String getName() {
    return name;
  }

  public String getTable() {
    return table;
  }

  public List<Field> getFields() {
    return fields;
  }

  public boolean isCustomer() {
    return customer;
  }

  @Override
  public boolean equals(Object o) {
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    Entity entity = (Entity) o;
    return customer == entity.customer && Objects.equals(fields, entity.fields) &&
        Objects.equals(table, entity.table) && Objects.equals(name, entity.name);
  }

  @Override
  public int hashCode() {
    return Objects.hash(fields, table, name, customer);
  }
}
