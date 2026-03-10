package streams.examples.etl;

import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import java.io.IOException;
import java.sql.Connection;
import java.util.List;
import org.apache.spark.sql.SparkSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import streams.examples.config.EtlConfig;
import streams.examples.config.JdbcConfig;
import streams.examples.etl.extract.DatasetGenerator;
import streams.examples.etl.extract.EtlSources;
import streams.examples.etl.load.CustomersTableWriter;
import streams.examples.etl.load.DatabaseBootstrap;
import streams.examples.etl.transform.DataProcessor;
import streams.examples.etl.transform.JoiningLogic;
import streams.examples.model.Entity;
import streams.examples.model.Source;

/**
 * Orchestrates the ETL pipeline: embedded Postgres, schema bootstrap, chunk processing.
 */
public class EtlOrchestrator {

  private static final Logger LOG = LoggerFactory.getLogger(EtlOrchestrator.class);

  private static final int JDBC_BATCH_SIZE = 500;

  private final EtlConfig etlConfig;
  private final DatasetGenerator datasetGenerator;
  private final DatabaseBootstrap databaseBootstrap;

  public EtlOrchestrator(
      EtlConfig etlConfig,
      DatasetGenerator datasetGenerator,
      DatabaseBootstrap databaseBootstrap) {
    this.etlConfig = etlConfig;
    this.datasetGenerator = datasetGenerator;
    this.databaseBootstrap = databaseBootstrap;
  }

  /**
   * Runs the full ETL pipeline.
   */
  public void run(SparkSession spark) throws Exception {
    LOG.info("Starting embedded PostgreSQL instance...");
    EmbeddedPostgres embeddedPostgres =
        EmbeddedPostgres.builder().setPort(etlConfig.getEmbeddedPostgresPort()).start();

    JdbcConfig jdbcConfig = obtainJdbcConfig(embeddedPostgres);
    LOG.info("Embedded PostgreSQL started at JDBC URL: {}", jdbcConfig.getUrl());

    databaseBootstrap.createCustomersTableIfNotExists(jdbcConfig);

    Entity customerEntity = datasetGenerator.getCustomerEntity();
    List<Entity> customerIdBasedEntities = datasetGenerator.getNdgBasedEntities();

    DataProcessor dataProcessor = new DataProcessor(
        new JoiningLogic(),
        new CustomersTableWriter(jdbcConfig, JDBC_BATCH_SIZE));

    for (long chunkIdx = 0; chunkIdx < etlConfig.getNumberOfChunks(); chunkIdx++) {
      processChunk(spark, dataProcessor, chunkIdx, customerEntity, customerIdBasedEntities);
    }

    LOG.info("ETL completed. You can now connect to the embedded PostgreSQL using this JDBC URL:");
    LOG.info("    {}", jdbcConfig.getUrl());
    LOG.info("Press CTRL+C to terminate the application and shut down the embedded database.");
  }

  private JdbcConfig obtainJdbcConfig(EmbeddedPostgres embeddedPostgres) throws Exception {
    try (Connection conn = embeddedPostgres.getPostgresDatabase().getConnection()) {
      String jdbcUrl = conn.getMetaData().getURL();
      return etlConfig.toJdbcConfig(jdbcUrl);
    }
  }

  private void processChunk(
      SparkSession spark,
      DataProcessor dataProcessor,
      long chunkIdx,
      Entity customerEntity,
      List<Entity> customerIdBasedEntities) throws IOException {
    LOG.info("Generating synthetic sources for chunk [{}]...", chunkIdx);

    long startIdx = etlConfig.getNdgsPerChunk() * chunkIdx;
    long endIdx = etlConfig.getNdgsPerChunk() * (1 + chunkIdx);

    Source customerSource = datasetGenerator.generateCustomerSource(spark, customerEntity, startIdx, endIdx);
    List<Source> customerIdBasedSources =
        datasetGenerator.generateNdgBasedSources(spark, customerIdBasedEntities, startIdx, endIdx);

    EtlSources sources =
        new EtlSources(customerSource, customerIdBasedSources);

    dataProcessor.transformAndLoad(spark, sources);
  }
}