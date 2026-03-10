package streams.examples.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import java.io.Serializable;
import java.util.Objects;

public class DefaultDistribution implements ProbabilityDistribution, Serializable {
  private final String defaultDistribution = "defaultDistribution";

  @JsonCreator
  public DefaultDistribution() {
  }

  public String getDefaultDistribution() {
    return defaultDistribution;
  }

  @Override
  public boolean equals(Object o) {
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    DefaultDistribution that = (DefaultDistribution) o;
    return Objects.equals(defaultDistribution, that.defaultDistribution);
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(defaultDistribution);
  }

  @Override
  public FieldValue<?> pickRandom(double r) {
    return null;
  }
}
