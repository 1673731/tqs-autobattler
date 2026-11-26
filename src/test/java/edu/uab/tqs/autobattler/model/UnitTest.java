package edu.uab.tqs.autobattler.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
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

  /**
   * Caixa negra - valors limit respecte la vida actual (100):
   * vida-1 (queda 1), vida exacta (queda 0) i vida+1 (no pot quedar negativa: queda 0).
   */
  @ParameterizedTest
  @CsvSource({"99, 1", "100, 0", "101, 0", "1000, 0"})
  void takeDamageAroundHealthLimit(int damage, int expectedHealth) {
    Unit unit = new Unit("Cavaller", 3, 100, 20, Trait.GUERRER);
    unit.takeDamage(damage);
    assertEquals(expectedHealth, unit.getHealth());
  }

  /**
   * Caixa negra - valor limit inferior valid: dany 0 no canvia la vida.
   */
  @Test
  void takeDamageZeroDoesNotChangeHealth() {
    Unit unit = new Unit("Cavaller", 3, 100, 20, Trait.GUERRER);
    unit.takeDamage(0);
    assertEquals(100, unit.getHealth());
  }

  /**
   * Caixa negra - particio invalida (dany negatiu) amb la frontera -1:
   * no es pot "curar" amb dany negatiu, es llança excepcio i la vida no canvia.
   */
  @Test
  void takeDamageNegativeThrows() {
    Unit unit = new Unit("Cavaller", 3, 100, 20, Trait.GUERRER);
    assertThrows(IllegalArgumentException.class, () -> unit.takeDamage(-1));
    assertEquals(100, unit.getHealth());
  }

  // ---------------------------------------------------------------------------
  // isAlive
  // ---------------------------------------------------------------------------

  /**
   * Caixa negra - particio "viva": una unitat nova (vida maxima) esta viva.
   */
  @Test
  void isAliveNewUnitIsAlive() {
    Unit unit = new Unit("Cavaller", 3, 100, 20, Trait.GUERRER);
    assertTrue(unit.isAlive());
  }

  /**
   * Caixa negra - valors limit de la vida: amb 1 de vida encara esta viva,
   * amb 0 de vida (frontera) ja esta morta.
   */
  @Test
  void isAliveLimitsOneAndZeroHealth() {
    Unit unit = new Unit("Cavaller", 3, 100, 20, Trait.GUERRER);
    unit.takeDamage(99);
    assertTrue(unit.isAlive());
    unit.takeDamage(1);
    assertFalse(unit.isAlive());
  }

  // ---------------------------------------------------------------------------
  // upgrade
  // ---------------------------------------------------------------------------

  /**
   * Caixa negra - particio valida: pujar d'1 a 2 estrelles.
   * La vida maxima i l'atac es dupliquen i la vida queda al maxim.
   */
  @Test
  void upgradeFromOneStarDoublesStats() {
    Unit unit = new Unit("Cavaller", 3, 100, 20, Trait.GUERRER);
    unit.upgrade();
    assertEquals(2, unit.getStars());
    assertEquals(200, unit.getMaxHealth());
    assertEquals(200, unit.getHealth());
    assertEquals(40, unit.getAttack());
  }

  /**
   * Caixa negra - valor limit superior valid: de 2 a 3 estrelles (maxim).
   * A mes, la unitat ferida recupera tota la vida en pujar d'estrella.
   */
  @Test
  void upgradeToMaxStarsAndRestoresHealth() {
    Unit unit = new Unit("Cavaller", 3, 100, 20, Trait.GUERRER);
    unit.upgrade();
    unit.takeDamage(50);
    unit.upgrade();
    assertEquals(3, unit.getStars());
    assertEquals(400, unit.getMaxHealth());
    assertEquals(400, unit.getHealth());
    assertEquals(80, unit.getAttack());
  }

  /**
   * Caixa negra - particio invalida (frontera): una unitat de 3 estrelles no pot pujar mes.
   * Es llança IllegalStateException i les estadistiques no canvien.
   */
  @Test
  void upgradeAtMaxStarsThrows() {
    Unit unit = new Unit("Cavaller", 3, 100, 20, Trait.GUERRER);
    unit.upgrade();
    unit.upgrade();
    assertThrows(IllegalStateException.class, unit::upgrade);
    assertEquals(3, unit.getStars());
    assertEquals(80, unit.getAttack());
  }

  // ---------------------------------------------------------------------------
  // restoreHealth
  // ---------------------------------------------------------------------------

  /**
   * Caixa negra - particio "unitat ferida": recupera tota la vida.
   */
  @Test
  void restoreHealthDamagedUnitGetsMaxHealth() {
    Unit unit = new Unit("Cavaller", 3, 100, 20, Trait.GUERRER);
    unit.takeDamage(40);
    unit.restoreHealth();
    assertEquals(100, unit.getHealth());
  }

  /**
   * Caixa negra - valors limit: unitat morta (vida 0) torna a estar viva amb vida maxima,
   * i unitat amb la vida al maxim es queda igual.
   */
  @Test
  void restoreHealthLimitsDeadAndFullUnit() {
    Unit dead = new Unit("Cavaller", 3, 100, 20, Trait.GUERRER);
    dead.takeDamage(100);
    dead.restoreHealth();
    assertTrue(dead.isAlive());
    assertEquals(100, dead.getHealth());

    Unit full = new Unit("Cavaller", 3, 100, 20, Trait.GUERRER);
    full.restoreHealth();
    assertEquals(100, full.getHealth());
  }

  // ---------------------------------------------------------------------------
  // getSellValue
  // ---------------------------------------------------------------------------

  /**
   * Caixa negra - particio "1 estrella": es ven pel seu cost.
   */
  @Test
  void getSellValueOneStarIsCost() {
    Unit unit = new Unit("Cavaller", 3, 100, 20, Trait.GUERRER);
    assertEquals(3, unit.getSellValue());
  }

  /**
   * Caixa blanca - loop testing del bucle simple de getSellValue (itera stars-1 vegades,
   * maxim 2): 0 iteracions (1 estrella), 1 iteracio (2 estrelles) i el maxim de
   * 2 iteracions (3 estrelles). Cada estrella extra triplica el valor
   * (fan falta 3 unitats per pujar d'estrella).
   */
  @ParameterizedTest
  @CsvSource({"0, 3", "1, 9", "2, 27"})
  void getSellValueLoopTesting(int upgrades, int expectedValue) {
    Unit unit = new Unit("Cavaller", 3, 100, 20, Trait.GUERRER);
    for (int i = 0; i < upgrades; i++) {
      unit.upgrade();
    }
    assertEquals(expectedValue, unit.getSellValue());
  }
}
