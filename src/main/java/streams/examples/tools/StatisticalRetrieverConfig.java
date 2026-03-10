package streams.examples.tools;

import java.util.List;
import java.util.Objects;

/**
 * Configuration for {@link StatisticalInfoRetriever}.
 * Credentials should be loaded from environment or a secure store in production.
 */
public final class StatisticalRetrieverConfig {

  public static final int DEFAULT_CARDINALITY_THRESHOLD = 200;
  private static final String DEFAULT_JDBC_URL = "jdbc:dremio:direct=<host>:<port>";
  private static final String DEFAULT_DB_NAME = "YOUR_DATABASE";
  private static final String DEFAULT_SCHEMA_NAME = "YOUR_SCHEMA";
  private static final List<String> DEFAULT_TABLE_NAMES = List.of(
      "CUSTOMER", "ACCOUNT", "ADDRESS", "BRANCH"
  );
  private static final List<String> DEFAULT_ENTITY_NAMES = List.of(
      "customer", "account", "address", "branch"
  );

  private static final String CUSTOMER_TABLE = "CUSTOMER";

  private final String jdbcUrl;
  private final String username;
  private final String password;
  private final String databaseName;
  private final String schemaName;
  private final String outputPath;
  private final int cardinalityThreshold;
  private final List<String> tableNames;
  private final List<String> entityNames;
  private final String customerTableName;

  private StatisticalRetrieverConfig(Builder builder) {
    this.jdbcUrl = builder.jdbcUrl;
    this.username = builder.username;
    this.password = builder.password;
    this.databaseName = builder.databaseName;
    this.schemaName = builder.schemaName;
    this.outputPath = builder.outputPath;
    this.cardinalityThreshold = builder.cardinalityThreshold;
    this.tableNames = List.copyOf(builder.tableNames);
    this.entityNames = List.copyOf(builder.entityNames);
    this.customerTableName = builder.customerTableName;
  }

  public static Builder builder(String username, String password) {
    return new Builder(username, password);
  }

  public String getJdbcUrl() {
    return jdbcUrl;
  }

  public String getUsername() {
    return username;
  }

  public String getPassword() {
    return password;
  }

  public String getDatabaseName() {
    return databaseName;
  }

  public String getSchemaName() {
    return schemaName;
  }

  public String getOutputPath() {
    return outputPath;
  }

  public int getCardinalityThreshold() {
    return cardinalityThreshold;
  }

  public List<String> getTableNames() {
    return tableNames;
  }

  public List<String> getEntityNames() {
    return entityNames;
  }

  public String getCustomerTableName() {
    return customerTableName;
  }

  public static final class Builder {
    private final String username;
    private final String password;
    private String jdbcUrl = DEFAULT_JDBC_URL;
    private String databaseName = DEFAULT_DB_NAME;
    private String schemaName = DEFAULT_SCHEMA_NAME;
    private String outputPath;
    private int cardinalityThreshold = DEFAULT_CARDINALITY_THRESHOLD;
    private List<String> tableNames = DEFAULT_TABLE_NAMES;
    private List<String> entityNames = DEFAULT_ENTITY_NAMES;
    private final String customerTableName = CUSTOMER_TABLE;

    private Builder(String username, String password) {
      this.username = Objects.requireNonNull(username, "username must not be null");
      this.password = Objects.requireNonNull(password, "password must not be null");
    }

    public Builder jdbcUrl(String jdbcUrl) {
      this.jdbcUrl = jdbcUrl;
      return this;
    }

    public Builder databaseName(String databaseName) {
      this.databaseName = databaseName;
      return this;
    }

    public Builder schemaName(String schemaName) {
      this.schemaName = schemaName;
      return this;
    }

    public Builder outputPath(String outputPath) {
      this.outputPath = outputPath;
      return this;
    }

    public Builder cardinalityThreshold(int cardinalityThreshold) {
      this.cardinalityThreshold = cardinalityThreshold;
      return this;
    }

    public Builder tableNames(List<String> tableNames) {
      this.tableNames = tableNames;
      return this;
    }

    public Builder entityNames(List<String> entityNames) {
      this.entityNames = entityNames;
      return this;
    }

    public StatisticalRetrieverConfig build() {
      if (outputPath == null || outputPath.isBlank()) {
        throw new IllegalStateException("outputPath must be set");
      }
      if (tableNames.size() != entityNames.size()) {
        throw new IllegalStateException("tableNames and entityNames must have the same size");
      }
      return new StatisticalRetrieverConfig(this);
    }
  }
}
