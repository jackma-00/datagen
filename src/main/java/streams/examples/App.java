package streams.examples;

import org.apache.spark.sql.SparkSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import streams.examples.config.EtlConfig;
import streams.examples.etl.EtlOrchestrator;
import streams.examples.etl.extract.DatasetGenerator;
import streams.examples.etl.load.DatabaseBootstrap;

/**
 * ETL demo application entry point.
 */
public class App {

  private static final Logger LOG = LoggerFactory.getLogger(App.class);

  public static void main(String[] args) throws Exception {
    LOG.info("Running ETL demo application");

    EtlConfig etlConfig = EtlConfig.defaults();
    DatasetGenerator datasetGenerator =
        new DatasetGenerator(etlConfig.getProbabilityFilePath(), etlConfig.getSchemaBasePattern());
    DatabaseBootstrap databaseBootstrap = new DatabaseBootstrap();
    EtlOrchestrator orchestrator =
        new EtlOrchestrator(etlConfig, datasetGenerator, databaseBootstrap);

    SparkSession spark = createSparkSession();

    try {
      orchestrator.run(spark);

      LOG.info("Press CTRL+C to terminate the application and shut down the embedded database.");
      Thread.sleep(Long.MAX_VALUE);
    } catch (Exception e) {
      LOG.error("Error in ETL application", e);
      throw new RuntimeException("Failed to run ETL application", e);
    } finally {
      spark.stop();
    }

    LOG.info("Application completed successfully");
  }

  public static SparkSession createSparkSession() {
    LOG.info("Creating SparkSession...");

    return SparkSession.builder()
        .master("local[*]")
        .config("spark.driver.bindAddress", "127.0.0.1")
        .getOrCreate();
  }
}
