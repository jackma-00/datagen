package streams.examples.etl.transform;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import streams.examples.model.Source;

public class JoiningLogic {

  public Dataset<Row> customerIdBasedJoin(
      SparkSession spark,
      Source customer,
      List<Source> otherSources) {

    Dataset<Row> joined = null;

    // process customer first + all other sources
    List<Source> all = new ArrayList<>();
    all.add(customer);
    all.addAll(otherSources);

    for (Source src : all) {

      Dataset<Row> preprocessed = preprocessNdgSource(
          spark, src.getDataset(), src.getSourceTableName());

      if (joined == null) {
        joined = embedCustomerColumn(spark, preprocessed, src.getSourceTableName());
        continue;
      }

      Dataset<Row> temporary = leftJoinOnBancaAndNdg(
          spark, joined, preprocessed, src.getSourceTableName());

      temporary = collectListFromAggregate(spark, temporary, src.getSourceTableName());

      joined = embedNewColumn(spark, temporary, src.getSourceTableName());
    }

    return joined;
  }

  private Dataset<Row> preprocessNdgSource(
      SparkSession spark, Dataset<Row> ds, String tableName) {

    ds.createOrReplaceTempView(tableName);

    String nonKeyCols = Arrays.stream(ds.columns())
        .filter(c -> !c.equals("BANK") && !c.equals("CUSTOMER_ID"))
        .collect(Collectors.joining(", "));

    String sql = String.format(
        "SELECT BANK, CUSTOMER_ID, struct(%s) AS %s FROM %s",
        nonKeyCols, tableName, tableName);

    return spark.sql(sql);
  }

  private Dataset<Row> embedCustomerColumn(
      SparkSession spark, Dataset<Row> ds, String colName) {

    ds.createOrReplaceTempView("pre");

    return spark.sql(String.format(
        "SELECT BANK, CUSTOMER_ID, struct(%s) AS flattened_data FROM pre",
        colName
    ));
  }

  private Dataset<Row> leftJoinOnBancaAndNdg(
      SparkSession spark, Dataset<Row> left, Dataset<Row> right, String columnName) {

    left.createOrReplaceTempView("L");
    right.createOrReplaceTempView("R");

    return spark.sql(String.format(
        "SELECT L.BANK, L.CUSTOMER_ID, L.flattened_data, R.%s FROM L LEFT JOIN R ON " +
            "L.BANK = R.BANK AND L.CUSTOMER_ID = R.CUSTOMER_ID",
        columnName
    ));
  }

  private Dataset<Row> collectListFromAggregate(
      SparkSession spark, Dataset<Row> toAggregate, String nestedColumn) {

    toAggregate.createOrReplaceTempView("pre");

    return spark.sql(String.format(
        "SELECT BANK, CUSTOMER_ID, flattened_data, collect_list(%s) AS %s " +
            "FROM pre GROUP BY BANK, CUSTOMER_ID, flattened_data",
        nestedColumn, nestedColumn
    ));
  }

  private Dataset<Row> embedNewColumn(
      SparkSession spark, Dataset<Row> toFlatten, String newColumnName) {

    toFlatten.createOrReplaceTempView("pre");

    return spark.sql(String.format(
        "SELECT BANK, CUSTOMER_ID, struct(flattened_data.*, %s) AS flattened_data FROM pre",
        newColumnName
    ));
  }
}