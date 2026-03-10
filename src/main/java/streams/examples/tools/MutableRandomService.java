package streams.examples.tools;

import com.github.javafaker.service.RandomService;
import java.util.Random;

public class MutableRandomService extends RandomService {
  private Random random;

  public MutableRandomService(Random random) {
    this.random = random;
  }

  public Random getRandom() {
    return random;
  }

  public void setRandom(Random random) {
    this.random = random;
  }

  public int nextInt(int n) {
    return this.random.nextInt(n);
  }

  public Integer nextInt(int min, int max) {
    return this.random.nextInt(max - min + 1) + min;
  }

  public long nextLong() {
    return this.random.nextLong();
  }

  public long nextLong(long n) {
    if (n <= 0L) {
      throw new IllegalArgumentException("bound must be positive");
    } else {
      long bits;
      long val;
      do {
        long randomLong = this.random.nextLong();
        bits = randomLong << 1 >>> 1;
        val = bits % n;
      } while (bits - val + (n - 1L) < 0L);

      return val;
    }
  }

  public double nextDouble() {
    return this.random.nextDouble();
  }

  public Boolean nextBoolean() {
    return this.random.nextBoolean();
  }

  public String hex() {
    return this.hex(8);
  }

  public String hex(int length) {
    char[] hexValues = new char[] {'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E', 'F'};
    StringBuilder hexString = new StringBuilder();

    for (int i = 0; i < length; ++i) {
      hexString.append(hexValues[this.nextInt(hexValues.length)]);
    }

    return hexString.toString();
  }
}
