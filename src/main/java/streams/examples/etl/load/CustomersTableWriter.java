package streams.examples.etl.load;

import static streams.examples.etl.transform.DataProcessor.Columns.BANK;
import static streams.examples.etl.transform.DataProcessor.Columns.CUSTOMER_ID;
import static streams.examples.etl.transform.DataProcessor.Columns.JSON_DATA;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Iterator;
import org.apache.spark.TaskContext;
import org.apache.spark.api.java.function.ForeachPartitionFunction;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import streams.examples.config.JdbcConfig;

/**
 * Appends rows to the customers table via JDBC.
 */
public class CustomersTableWriter {

  private static final Logger LOG = LoggerFactory.getLogger(CustomersTableWriter.class);

  private static final String TABLE_NAME = "customers";
  private static final String INSERT_SQL =
      "INSERT INTO " +
          TABLE_NAME +
          " (bank, customer_id, json_data) VALUES (?, ?, ?::jsonb)";

  private final JdbcConfig jdbcConfig;
  private final int batchSize;

  public CustomersTableWriter(JdbcConfig jdbcConfig, int batchSize) {
    this.jdbcConfig = jdbcConfig;
    this.batchSize = batchSize;
  }

  private static void writePartition(
      Iterator<Row> partition,
      String url,
      String username,
      String password,
      int batchSize) {
    int partitionId = TaskContext.getPartitionId();
    long rowCount = 0;

    try (Connection conn = DriverManager.getConnection(url, username, password);
         PreparedStatement ps = conn.prepareStatement(INSERT_SQL)) {
      int batch = 0;
      while (partition.hasNext()) {
        Row row = partition.next();
        ps.setObject(1, row.getAs(BANK));
        ps.setString(2, row.getAs(CUSTOMER_ID));
        ps.setString(3, row.getAs(JSON_DATA));
        ps.addBatch();
        if (++batch >= batchSize) {
          LOG.info("Partition [{}] inserted [{}] rows", partitionId, rowCount);
          ps.executeBatch();
          rowCount += batch;
          batch = 0;
        }
      }
      if (batch > 0) {
        ps.executeBatch();
      }
    } catch (SQLException e) {
      throw new RuntimeException("JDBC append failed", e);
    }
  }

  public void append(Dataset<Row> dataset) {
    String url = jdbcConfig.getUrl();
    String username = jdbcConfig.getUsername();
    String password = jdbcConfig.getPassword();
    int batch = batchSize;
    dataset.foreachPartition((ForeachPartitionFunction<Row>) partition ->
        writePartition(partition, url, username, password, batch));
  }
}
