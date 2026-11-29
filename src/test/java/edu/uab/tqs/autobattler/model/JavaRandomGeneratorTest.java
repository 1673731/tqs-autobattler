package edu.uab.tqs.autobattler.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Tests de la implementacio real de RandomGenerator.
 */
class JavaRandomGeneratorTest {

  /**
   * Caixa negra - els valors sempre son dins del rang [0, bound).
   * Es repeteix moltes vegades perque el resultat es aleatori.
   */
  @Test
  void nextIntAlwaysInRange() {
    JavaRandomGenerator random = new JavaRandomGenerator();
    for (int i = 0; i < 1000; i++) {
      int value = random.nextInt(5);
      assertTrue(value >= 0 && value < 5);
    }
  }

  /**
   * Caixa negra - valor limit: amb bound 1 l'unic resultat possible es 0.
   */
  @Test
  void nextIntBoundOneAlwaysZero() {
    assertEquals(0, new JavaRandomGenerator().nextInt(1));
  }
}
