package streams.examples.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.Objects;

public class LongFieldValue implements FieldValue<Long>, Serializable {
  private final long value;

  @JsonCreator
  public LongFieldValue(@JsonProperty("value") long value) {
    this.value = value;
  }

  @Override
  public Long getValue() {
    return value;
  }

  @Override
  public boolean equals(Object o) {
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    LongFieldValue that = (LongFieldValue) o;
    return value == that.value;
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(value);
  }
}
