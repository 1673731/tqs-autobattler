package edu.uab.tqs.autobattler.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * Tests de la classe Unit (classe de baix nivell del Model).
 */
class UnitTest {

  // ---------------------------------------------------------------------------
  // Constructor
  // ---------------------------------------------------------------------------

  /**
   * Caixa negra - particio equivalent valida: tots els parametres dins del rang.
   * Comprova que la unitat es crea amb els valors indicats, 1 estrella i la vida al maxim.
   */
  @Test
  void constructorValidValuesStoresAttributes() {
    Unit unit = new Unit("Cavaller", 3, 100, 20, Trait.GUERRER);

    assertEquals("Cavaller", unit.getName());
    assertEquals(3, unit.getCost());
    assertEquals(100, unit.getMaxHealth());
    assertEquals(100, unit.getHealth());
    assertEquals(20, unit.getAttack());
    assertEquals(Trait.GUERRER, unit.getTrait());
    assertEquals(1, unit.getStars());
  }
}
