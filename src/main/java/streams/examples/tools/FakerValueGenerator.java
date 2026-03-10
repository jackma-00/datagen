package streams.examples.tools;

import com.github.javafaker.Faker;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;

public class FakerValueGenerator {

  public static final String CATEGORY_ADDRESS = "Address";
  public static final String CATEGORY_CIVICO = "Civico";
  public static final String CATEGORY_CAP = "CAP";
  public static final String CATEGORY_COUNTRY_CODE = "Countrycode";
  public static final String CATEGORY_CITY_CODE = "Citycode";
  public static final String CATEGORY_CITY = "City";
  public static final String CATEGORY_OPERATORE = "Operatore";
  public static final String CATEGORY_NOME = "Nome";
  public static final String CATEGORY_GESTORE = "Gestore";

  private static final Map<String, BiFunction<Faker, Integer, Object>> categoryGenerators = new HashMap<>();

  static {
    categoryGenerators.put(CATEGORY_ADDRESS, (faker, len) -> faker.address().streetAddress());
    categoryGenerators.put(CATEGORY_CIVICO, (faker, len) -> faker.address().buildingNumber());
    categoryGenerators.put(CATEGORY_CAP, (faker, len) -> faker.address().zipCode());
    categoryGenerators.put(CATEGORY_COUNTRY_CODE, (faker, len) -> faker.address().countryCode());
    categoryGenerators.put(CATEGORY_CITY_CODE, (faker, len) -> faker.address().cityPrefix());
    categoryGenerators.put(CATEGORY_CITY, (faker, len) -> faker.address().city());
    categoryGenerators.put(CATEGORY_OPERATORE, (faker, len) -> faker.lorem().characters(len, true, true));
    categoryGenerators.put(CATEGORY_NOME, (faker, len) -> faker.name().fullName());
    // CATEGORY_GESTORE is handled by caller (needs CUSTOMER_ID)
  }

  public static Object generateValueByCategory(String category, Faker faker, int length, long id, int idLength) {
    if (category == null || category.isEmpty()) {
      return null;
    }
    if (CATEGORY_GESTORE.equals(category)) {
      return String.format("%0" + idLength + "d", id);
    }
    BiFunction<Faker, Integer, Object> generator = categoryGenerators.get(category);
    if (generator != null) {
      return generator.apply(faker, length);
    }
    return null;
  }
}
