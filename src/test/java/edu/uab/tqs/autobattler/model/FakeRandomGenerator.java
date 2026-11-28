package edu.uab.tqs.autobattler.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Mock object de RandomGenerator.
 * Retorna, en ordre, els valors indicats (i torna a començar quan s'acaben)
 * i registra els "bound" rebuts per verificar la interaccio.
 */
public class FakeRandomGenerator implements RandomGenerator {

  private final int[] values;
  private int index = 0;
  private final List<Integer> receivedBounds = new ArrayList<>();

  public FakeRandomGenerator(int... values) {
    this.values = values;
  }

  @Override
  public int nextInt(int bound) {
    receivedBounds.add(bound);
    int value = values[index % values.length];
    index++;
    return value;
  }

  /** Nombre de vegades que s'ha cridat nextInt. */
  public int getCallCount() {
    return receivedBounds.size();
  }

  /** Limits (bound) rebuts a cada crida, en ordre. */
  public List<Integer> getReceivedBounds() {
    return receivedBounds;
  }
}