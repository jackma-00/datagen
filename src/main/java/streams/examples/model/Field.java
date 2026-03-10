package streams.examples.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.Objects;

public class Field implements Serializable {
  private final String name;
  private final String type;
  private final long cardinality;
  private final ProbabilityDistribution probabilityDistribution;
  private final FieldValue<?> sample;

  @JsonCreator
  public Field(
      @JsonProperty("name") String name,
      @JsonProperty("type") String type,
      @JsonProperty("cardinality") long cardinality,
      @JsonProperty("probabilityDistribution") ProbabilityDistribution probabilityDistribution,
      @JsonProperty("sample") FieldValue<?> sample
  ) {
    this.name = name;
    this.type = type;
    this.cardinality = cardinality;
    this.probabilityDistribution = probabilityDistribution;
    this.sample = sample;
  }

  public String getName() {
    return name;
  }

  public String getType() {
    return type;
  }

  public long getCardinality() {
    return cardinality;
  }

  public ProbabilityDistribution getProbabilityDistribution() {
    return probabilityDistribution;
  }

  public FieldValue<?> getSample() {
    return sample;
  }

  @Override
  public boolean equals(Object o) {
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    Field field = (Field) o;
    return cardinality == field.cardinality &&
        Objects.equals(name, field.name) &&
        Objects.equals(type, field.type) &&
        Objects.equals(probabilityDistribution, field.probabilityDistribution) &&
        Objects.equals(sample, field.sample);
  }

  @Override
  public int hashCode() {
    return Objects.hash(name, type, cardinality, probabilityDistribution, sample);
  }

  public FieldValue<?> generateSample(double r) {
    return probabilityDistribution.pickRandom(r);
  }
}
