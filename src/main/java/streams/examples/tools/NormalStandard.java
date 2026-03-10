package streams.examples.tools;

import java.util.Objects;

/**
 * Immutable value object holding mean and standard deviation of a normal distribution.
 */
public final class NormalStandard {

  private final double mean;
  private final double standardDeviation;

  public NormalStandard(double mean, double standardDeviation) {
    this.mean = mean;
    this.standardDeviation = standardDeviation;
  }

  public double getMean() {
    return mean;
  }

  public double getStandardDeviation() {
    return standardDeviation;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    NormalStandard that = (NormalStandard) o;
    return Double.compare(that.mean, mean) == 0 &&
        Double.compare(that.standardDeviation, standardDeviation) == 0;
  }

  @Override
  public int hashCode() {
    return Objects.hash(mean, standardDeviation);
  }
}
