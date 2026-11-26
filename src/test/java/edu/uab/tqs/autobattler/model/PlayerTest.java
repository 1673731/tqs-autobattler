package edu.uab.tqs.autobattler.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * Tests de la classe Player (classe de baix nivell del Model).
 */
class PlayerTest {

  // ---------------------------------------------------------------------------
  // Constructor
  // ---------------------------------------------------------------------------

  /**
   * Caixa negra - particio valida: un jugador nou comença amb 100 de vida,
   * 0 d'or, nivell 1 i 0 d'experiencia.
   */
  @Test
  void constructorInitialState() {
    Player player = new Player("Marc");
    assertEquals("Marc", player.getName());
    assertEquals(100, player.getHealth());
    assertEquals(0, player.getGold());
    assertEquals(1, player.getLevel());
    assertEquals(0, player.getXp());
  }

  // ---------------------------------------------------------------------------
  // addGold
  // ---------------------------------------------------------------------------

  /**
   * Caixa negra - particio valida: afegir una quantitat positiva d'or.
   */
  @Test
  void addGoldPositiveIncreasesGold() {
    Player player = new Player("Marc");
    player.addGold(5);
    assertEquals(5, player.getGold());
  }
}
