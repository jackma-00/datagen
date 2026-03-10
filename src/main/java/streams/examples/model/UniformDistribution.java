package streams.examples.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public class UniformDistribution implements ProbabilityDistribution, Serializable {
  private final double standardDeviation;
  private final double mean;
  private final double max;
  private final double min;

  @JsonCreator
  public UniformDistribution(
      @JsonProperty("mean") double mean, @JsonProperty("standardDeviation") double standardDeviation) {
    this.standardDeviation = standardDeviation;
    this.mean = mean;
    this.max = mean + 2 * standardDeviation;
    this.min = mean - 2 * standardDeviation;
  }

  public double getMean() {
    return mean;
  }

  public double getStandardDeviation() {
    return standardDeviation;
  }

  @Override
  public boolean equals(Object o) {
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    UniformDistribution that = (UniformDistribution) o;
    return Double.compare(mean, that.mean) == 0 && Double.compare(standardDeviation, that.standardDeviation) == 0;
  }

  @Override
  public int hashCode() {
    return Objects.hash(mean, standardDeviation);
  }

  @Override
  public FieldValue<?> pickRandom(double r) {
    double value = r * (max - min) + min;
    BigDecimal bigDecimalValue = new BigDecimal(value).setScale(2, RoundingMode.HALF_UP);
    return new DecimalFieldValue(bigDecimalValue);
  }
}
