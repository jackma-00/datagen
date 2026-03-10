package streams.examples.etl.load;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import streams.examples.config.JdbcConfig;

/**
 * Bootstraps database schema (creates tables if not present).
 */
public class DatabaseBootstrap {

  private static final Logger LOG = LoggerFactory.getLogger(DatabaseBootstrap.class);

  private static final String CUSTOMERS_DDL =
      "CREATE TABLE IF NOT EXISTS customers (" +
          "bank DECIMAL(5,0), customer_id VARCHAR(255), json_data JSONB, " +
          "PRIMARY KEY (bank, customer_id))";

  public void createCustomersTableIfNotExists(JdbcConfig jdbcConfig) throws SQLException {
    try (Connection conn =
             DriverManager.getConnection(
                 jdbcConfig.getUrl(),
                 jdbcConfig.getUsername(),
                 jdbcConfig.getPassword());
         Statement stmt = conn.createStatement()) {
      stmt.execute(CUSTOMERS_DDL);
      LOG.info("Pre-created table 'customers' (bank DECIMAL(5,0), customer_id VARCHAR, json_data JSONB)");
    }
  }
}
