package streams.examples.model;

import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;

public class Source {
  private final String sourceTableName;
  private final Dataset<Row> dataset;

  public Source(String sourceTableName, Dataset<Row> dataset) {
    this.sourceTableName = sourceTableName;
    this.dataset = dataset;
  }

  public String getSourceTableName() {
    return sourceTableName;
  }

  public Dataset<Row> getDataset() {
    return dataset;
  }
}
