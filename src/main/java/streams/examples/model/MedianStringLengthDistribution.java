package streams.examples.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.Objects;

public class MedianStringLengthDistribution implements ProbabilityDistribution, Serializable {
  private final String columnName;
  private final double averageLength;
  private final String inferredColumnCategory;

  @JsonCreator
  public MedianStringLengthDistribution(
      @JsonProperty("columnName") String columnName, @JsonProperty("averageLength") double averageLength) {
    this.columnName = columnName;
    this.averageLength = averageLength;
    inferredColumnCategory = inferColumnCategory(columnName);
  }

  private static String inferColumnCategory(String columnName) {
    switch (columnName) {
      case "STREET_NAME":
        return "Address";
      case "HOUSE_NUMBER":
        return "Civico";
      case "POSTAL_CODE":
        return "CAP";
      case "COUNTRY":
        return "Countrycode";
      case "MUNICIPALITY":
      case "DISTRICT_1":
        return "Citycode";
      case "POSTAL_LOCALITY":
      case "PRIMARY_MUNICIPALITY_DESC":
        return "City";
      case "OPERATOR":
        return "Operatore";
      case "HOLDER_NAME_A":
      case "HOLDER_NAME_B":
      case "AGGREGATE_HOLDER":
      case "RELATIONSHIP_HOLDER":
        return "Nome";
      case "MANAGER":
      case "TG_GESTORE":
        return "Gestore";
      default:
        return "";
    }
  }

  public String getColumnName() {
    return columnName;
  }

  public double getAverageLength() {
    return averageLength;
  }

  public String getInferredColumnCategory() {
    return inferredColumnCategory;
  }

  @Override
  public boolean equals(Object o) {
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    MedianStringLengthDistribution that = (MedianStringLengthDistribution) o;
    return
        Double.compare(averageLength, that.averageLength) == 0 &&
            Objects.equals(columnName, that.columnName) &&
            Objects.equals(inferredColumnCategory, that.inferredColumnCategory);
  }

  @Override
  public int hashCode() {
    return Objects.hash(columnName, averageLength, inferredColumnCategory);
  }

  @Override
  public FieldValue<?> pickRandom(double r) {
    return new StringFieldValue(inferredColumnCategory);
  }

  public FieldValue<?> pickRandom() {
    return pickRandom(1.0);
  }
}
