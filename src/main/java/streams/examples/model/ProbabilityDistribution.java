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
    @JsonSubTypes.Type(value = HistogramDistribution.class, name = "histogram"),
    @JsonSubTypes.Type(value = DefaultDistribution.class, name = "default"),
    @JsonSubTypes.Type(value = UniformDistribution.class, name = "uniform"),
    @JsonSubTypes.Type(value = MedianStringLengthDistribution.class, name = "median")
})
public interface ProbabilityDistribution extends Serializable {
  FieldValue<?> pickRandom(double r);
}
