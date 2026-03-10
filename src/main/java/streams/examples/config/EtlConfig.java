package streams.examples.config;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;

/**
 * ETL application configuration. Immutable value object with sensible defaults.
 */
public final class EtlConfig {

  private final String probabilityFilePath;
  private final String schemaBasePattern;
  private final int numberOfChunks;
  private final int idsPerChunk;
  private final int embeddedPostgresPort;
  private final String dbUsername;
  private final String dbPassword;

  public EtlConfig(
      String probabilityFilePath,
      String schemaBasePattern,
      int numberOfChunks,
      int idsPerChunk,
      int embeddedPostgresPort,
      String dbUsername,
      String dbPassword) {
    this.probabilityFilePath = Objects.requireNonNull(probabilityFilePath, "probabilityFilePath");
    this.schemaBasePattern = Objects.requireNonNull(schemaBasePattern, "schemaBasePattern");
    this.numberOfChunks = numberOfChunks;
    this.idsPerChunk = idsPerChunk;
    this.embeddedPostgresPort = embeddedPostgresPort;
    this.dbUsername = Objects.requireNonNull(dbUsername, "dbUsername");
    this.dbPassword = Objects.requireNonNull(dbPassword, "dbPassword");
  }

  /**
   * Creates config with default paths relative to project root (etl/assets) and default values.
   */
  public static EtlConfig defaults() {
    Path srcBase = Paths.get("src", "main/resources").toAbsolutePath();
    String probabilityFilePath = srcBase.resolve("prob").resolve("prob-dist.json").toString();
    String schemaBasePattern =
        srcBase.resolve("schemas").resolve("spark").resolve("%s-schema.json").toString();
    return new EtlConfig(
        probabilityFilePath,
        schemaBasePattern,
        1,
        10,
        54608,
        "postgres",
        "postgres");
  }

  public String getProbabilityFilePath() {
    return probabilityFilePath;
  }

  public String getSchemaBasePattern() {
    return schemaBasePattern;
  }

  public int getNumberOfChunks() {
    return numberOfChunks;
  }

  public int getNdgsPerChunk() {
    return idsPerChunk;
  }

  public int getEmbeddedPostgresPort() {
    return embeddedPostgresPort;
  }

  public JdbcConfig toJdbcConfig(String jdbcUrl) {
    return new JdbcConfig(jdbcUrl, dbUsername, dbPassword);
  }
}
