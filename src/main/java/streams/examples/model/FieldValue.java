package streams.examples.model;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import java.io.Serializable;

@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.PROPERTY,
    property = "type"
)
@JsonSubTypes({
    @JsonSubTypes.Type(value = StringFieldValue.class, name = "string"),
    @JsonSubTypes.Type(value = LongFieldValue.class, name = "long"),
    @JsonSubTypes.Type(value = DecimalFieldValue.class, name = "decimal"),
})
public interface FieldValue<T> extends Serializable {
  T getValue();
}
