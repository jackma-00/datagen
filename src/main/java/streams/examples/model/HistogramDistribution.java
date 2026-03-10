package streams.examples.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.Objects;
import java.util.TreeMap;

public class HistogramDistribution implements ProbabilityDistribution, Serializable {
  private final TreeMap<Double, FieldValue<?>> histogramDistribution;

  @JsonCreator
  public HistogramDistribution(
      @JsonProperty("histogramDistribution") TreeMap<Double, FieldValue<?>> histogramDistribution
  ) {
    this.histogramDistribution = histogramDistribution;
  }

  public TreeMap<Double, FieldValue<?>> getHistogramDistribution() {
    return histogramDistribution;
  }

  @Override
  public boolean equals(Object o) {
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    HistogramDistribution that = (HistogramDistribution) o;
    return Objects.equals(histogramDistribution, that.histogramDistribution);
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(histogramDistribution);
  }

  @Override
  public FieldValue<?> pickRandom(double r) {
    Double higherKey = histogramDistribution.higherKey(r) == null ? 1.0 : histogramDistribution.higherKey(r);
    return histogramDistribution.get(higherKey);
  }
}
