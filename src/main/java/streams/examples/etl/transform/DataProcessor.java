package streams.examples.etl.transform;

import static org.apache.spark.sql.functions.col;
import static org.apache.spark.sql.functions.to_json;

import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import streams.examples.etl.extract.EtlSources;
import streams.examples.etl.load.CustomersTableWriter;

/**
 * Join-based ETL: joins sources on (bank, customer_id), merges payloads into JSONB, writes to customers table.
 */
public class DataProcessor {

  private static final Logger LOG = LoggerFactory.getLogger(DataProcessor.class);
  private static final String TABLE_CUSTOMERS = "customers";
  private final JoiningLogic joiningLogic;
  private final CustomersTableWriter customersWriter;

  public DataProcessor(JoiningLogic joiningLogic, CustomersTableWriter customersWriter) {
    this.joiningLogic = joiningLogic;
    this.customersWriter = customersWriter;
  }

  /**
   * Transforms and loads ETL sources into the customers table.
   */
  public void transformAndLoad(SparkSession spark, EtlSources sources) {
    if (sources.getNdgBasedSources().isEmpty()) {
      LOG.warn("No CUSTOMER_ID-based sources provided; skipping write");
      return;
    }

    LOG.info("Processing data from {} source(s)...", sources.getNdgBasedSources().size());
    LOG.info("Writing de-normalised data to PostgreSQL table '{}'", TABLE_CUSTOMERS);

    Dataset<Row> idJoined = joiningLogic.customerIdBasedJoin(
        spark, sources.getCustomerSource(), sources.getNdgBasedSources());

    Dataset<Row> jsonReady = idJoined
        .withColumn(Columns.JSON_DATA, to_json(col(Columns.FLATTENED_DATA)))
        .select(col(Columns.BANK), col(Columns.CUSTOMER_ID), col(Columns.JSON_DATA));

    customersWriter.append(jsonReady);

    LOG.info("Data processing and PostgreSQL load completed");
  }

  /**
   * Column names used in the ETL pipeline.
   */
  public static final class Columns {
    public static final String BANK = "bank";
    public static final String CUSTOMER_ID = "customer_id";
    public static final String FLATTENED_DATA = "flattened_data";
    public static final String JSON_DATA = "json_data";
  }
}
