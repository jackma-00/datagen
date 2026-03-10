package streams.examples.config;

import java.util.Objects;

/**
 * JDBC connection configuration. Immutable value object.
 */
public final class JdbcConfig {

  private final String url;
  private final String username;
  private final String password;

  public JdbcConfig(String url, String username, String password) {
    this.url = Objects.requireNonNull(url, "url");
    this.username = Objects.requireNonNull(username, "username");
    this.password = Objects.requireNonNull(password, "password");
  }

  public String getUrl() {
    return url;
  }

  public String getUsername() {
    return username;
  }

  public String getPassword() {
    return password;
  }
}
