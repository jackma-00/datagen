package streams.examples.tools;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Immutable value object holding column names and their data types for a table.
 */
public final class ColumnDescriptor {

  private final List<String> columnNames;
  private final List<String> columnTypes;

  public ColumnDescriptor(List<String> columnNames, List<String> columnTypes) {
    this.columnNames = Collections.unmodifiableList(
        Objects.requireNonNull(columnNames, "columnNames must not be null"));
    this.columnTypes = Collections.unmodifiableList(
        Objects.requireNonNull(columnTypes, "columnTypes must not be null"));
  }

  public List<String> getColumnNames() {
    return columnNames;
  }

  public List<String> getColumnTypes() {
    return columnTypes;
  }
}
