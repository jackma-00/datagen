package streams.examples.etl.extract;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import streams.examples.model.Source;

/**
 * Bundle of ETL source datasets. Immutable value object.
 */
public final class EtlSources {

  private final Source customerSource;
  private final List<Source> customerIdBasedSources;

  public EtlSources(
      Source customerSource,
      List<Source> customerIdBasedSources) {
    this.customerSource = Objects.requireNonNull(customerSource, "customerSource");
    this.customerIdBasedSources =
        customerIdBasedSources != null ? List.copyOf(customerIdBasedSources) : Collections.emptyList();
  }

  public Source getCustomerSource() {
    return customerSource;
  }

  public List<Source> getNdgBasedSources() {
    return customerIdBasedSources;
  }
}
