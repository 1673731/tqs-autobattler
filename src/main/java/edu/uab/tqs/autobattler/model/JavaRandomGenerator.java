package edu.uab.tqs.autobattler.model;

import java.util.Random;

/**
 * Implementacio real de RandomGenerator basada en java.util.Random.
 */
public class JavaRandomGenerator implements RandomGenerator {

  private final Random random = new Random();

  @Override
  public int nextInt(int bound) {
    return random.nextInt(bound);
  }
}