package edu.uab.tqs.autobattler.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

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

  /**
   * Caixa negra - valors limit i frontera del cost (rang valid [1, 5]).
   * 1 i 5 son els limits valids: s'han d'acceptar.
   */
  @ParameterizedTest
  @ValueSource(ints = {1, 5})
  void constructorCostOnValidLimitsIsAccepted(int cost) {
    Unit unit = new Unit("Unitat", cost, 100, 10, Trait.MAG);
    assertEquals(cost, unit.getCost());
  }

  /**
   * Caixa negra - valors frontera del cost fora del rang (0 i 6) i particions invalides
   * (negatiu i molt gran). S'ha de llançar IllegalArgumentException (precondicio).
   */
  @ParameterizedTest
  @ValueSource(ints = {-5, 0, 6, 100})
  void constructorCostOutOfRangeThrows(int cost) {
    assertThrows(IllegalArgumentException.class, () -> new Unit("Unitat", cost, 100, 10, Trait.MAG));
  }

  /**
   * Caixa negra - vida maxima: particio valida (> 0) amb el seu limit 1,
   * i particio invalida (<= 0) amb la frontera 0 i un valor negatiu.
   */
  @Test
  void constructorMaxHealthLimits() {
    assertEquals(1, new Unit("Unitat", 1, 1, 10, Trait.MAG).getMaxHealth());
    assertThrows(IllegalArgumentException.class, () -> new Unit("Unitat", 1, 0, 10, Trait.MAG));
    assertThrows(IllegalArgumentException.class, () -> new Unit("Unitat", 1, -10, 10, Trait.MAG));
  }

  /**
   * Caixa negra - atac: particio valida (>= 0) amb el limit 0,
   * i particio invalida (< 0) amb la frontera -1.
   */
  @Test
  void constructorAttackLimits() {
    assertEquals(0, new Unit("Unitat", 1, 100, 0, Trait.MAG).getAttack());
    assertThrows(IllegalArgumentException.class, () -> new Unit("Unitat", 1, 100, -1, Trait.MAG));
  }

  /**
   * Caixa negra - particions invalides dels objectes: nom null, nom buit i sinergia null.
   */
  @Test
  void constructorInvalidNameOrTraitThrows() {
    assertThrows(IllegalArgumentException.class, () -> new Unit(null, 1, 100, 10, Trait.MAG));
    assertThrows(IllegalArgumentException.class, () -> new Unit("  ", 1, 100, 10, Trait.MAG));
    assertThrows(IllegalArgumentException.class, () -> new Unit("Unitat", 1, 100, 10, null));
  }

  // ---------------------------------------------------------------------------
  // takeDamage
  // ---------------------------------------------------------------------------

  /**
   * Caixa negra - particio valida: dany positiu menor que la vida actual.
   * La vida es redueix exactament en el dany rebut.
   */
  @Test
  void takeDamageLowerThanHealthReducesHealth() {
    Unit unit = new Unit("Cavaller", 3, 100, 20, Trait.GUERRER);
    unit.takeDamage(30);
    assertEquals(70, unit.getHealth());
  }
}
