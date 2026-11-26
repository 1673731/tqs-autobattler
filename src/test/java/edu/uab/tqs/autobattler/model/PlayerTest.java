package edu.uab.tqs.autobattler.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.junit.jupiter.params.provider.CsvSource;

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

  /**
   * Caixa negra - particions invalides del nom: null i buit.
   */
  @Test
  void constructorInvalidNameThrows() {
    assertThrows(IllegalArgumentException.class, () -> new Player(null));
    assertThrows(IllegalArgumentException.class, () -> new Player(""));
  }

  /**
   * Caixa negra - valor limit: afegir 0 d'or no canvia res;
   * l'or s'acumula entre crides.
   */
  @Test
  void addGoldZeroAndAccumulates() {
    Player player = new Player("Marc");
    player.addGold(0);
    assertEquals(0, player.getGold());
    player.addGold(3);
    player.addGold(4);
    assertEquals(7, player.getGold());
  }

  /**
   * Caixa negra - particio invalida (or negatiu) amb la frontera -1.
   */
  @Test
  void addGoldNegativeThrows() {
    Player player = new Player("Marc");
    assertThrows(IllegalArgumentException.class, () -> player.addGold(-1));
    assertEquals(0, player.getGold());
  }

  // ---------------------------------------------------------------------------
  // spendGold
  // ---------------------------------------------------------------------------

  /**
   * Caixa negra - particio valida: gastar menys or del que es te.
   */
  @Test
  void spendGoldLessThanAvailable() {
    Player player = new Player("Marc");
    player.addGold(10);
    player.spendGold(3);
    assertEquals(7, player.getGold());
  }

  /**
   * Caixa negra - valors limit respecte l'or disponible (10):
   * gastar exactament 10 (queda 0) es valid; gastar 11 (frontera) no es pot
   * i l'or no canvia.
   */
  @Test
  void spendGoldLimits() {
    Player player = new Player("Marc");
    player.addGold(10);
    assertThrows(IllegalStateException.class, () -> player.spendGold(11));
    assertEquals(10, player.getGold());
    player.spendGold(10);
    assertEquals(0, player.getGold());
  }

  /**
   * Caixa negra - particio invalida: quantitat negativa (frontera -1).
   */
  @Test
  void spendGoldNegativeThrows() {
    Player player = new Player("Marc");
    player.addGold(10);
    assertThrows(IllegalArgumentException.class, () -> player.spendGold(-1));
    assertEquals(10, player.getGold());
  }

  // ---------------------------------------------------------------------------
  // calculateInterest
  // ---------------------------------------------------------------------------

  /**
   * Caixa negra - particio "or entre 10 i 49": 1 d'interes per cada 10 d'or.
   */
  @Test
  void calculateInterestOneGoldPerTen() {
    Player player = new Player("Marc");
    player.addGold(30);
    assertEquals(3, player.calculateInterest());
  }

  /**
   * Automatitzacio - data driven: els casos es llegeixen del fitxer interest.csv.
   * Caixa negra: cobreix les particions [0-9], [10-49], [&gt;= 50] i tots els
   * valors limit i frontera (0, 9, 10, 11, 19, 20, 49, 50, 51). L'interes maxim es 5.
   */
  @ParameterizedTest(name = "or={0} -> interes={1} ({2})")
  @CsvFileSource(resources = "/interest.csv", numLinesToSkip = 1)
  void calculateInterestDataDriven(int gold, int expectedInterest, String description) {
    Player player = new Player("Marc");
    player.addGold(gold);
    assertEquals(expectedInterest, player.calculateInterest(), description);
  }

  // ---------------------------------------------------------------------------
  // takeDamage / isEliminated
  // ---------------------------------------------------------------------------

  /**
   * Caixa negra - particio valida: perdre una ronda resta vida i el jugador segueix en joc.
   */
  @Test
  void takeDamageReducesHealth() {
    Player player = new Player("Marc");
    player.takeDamage(15);
    assertEquals(85, player.getHealth());
    assertFalse(player.isEliminated());
  }

  /**
   * Caixa negra - valors limit de la vida (100): perdre 99 (queda 1, segueix en joc),
   * perdre 100 (queda 0, eliminat) i perdre 101 (frontera: la vida no pot ser negativa).
   */
  @ParameterizedTest
  @CsvSource({"99, 1, false", "100, 0, true", "101, 0, true"})
  void takeDamageLimits(int damage, int expectedHealth, boolean eliminated) {
    Player player = new Player("Marc");
    player.takeDamage(damage);
    assertEquals(expectedHealth, player.getHealth());
    assertEquals(eliminated, player.isEliminated());
  }

  /**
   * Caixa negra - particio invalida: dany negatiu (frontera -1).
   */
  @Test
  void takeDamageNegativeThrows() {
    Player player = new Player("Marc");
    assertThrows(IllegalArgumentException.class, () -> player.takeDamage(-1));
    assertEquals(100, player.getHealth());
  }

  // ---------------------------------------------------------------------------
  // addXp
  // ---------------------------------------------------------------------------

  /**
   * Caixa negra - particio "no arriba al seguent nivell": l'experiencia s'acumula.
   */
  @Test
  void addXpBelowThresholdAccumulates() {
    Player player = new Player("Marc");
    player.addXp(2);
    assertEquals(2, player.getXp());
    assertEquals(1, player.getLevel());
  }

  /**
   * Automatitzacio - data driven amb levels.csv.
   * Caixa negra: valors limit de cada nivell (xp necessaria = nivell * 4; acumulada:
   * 4, 12, 24, 40, 60).
   * Caixa blanca - loop testing del bucle while de pujada de nivell: 0, 1, 2 iteracions,
   * un valor tipic (3), max-1 (4), max (5) i intent de max+1 (el bucle s'atura pel nivell maxim).
   */
  @ParameterizedTest(name = "+{0} xp -> nivell {1}, xp {2} ({3})")
  @CsvFileSource(resources = "/levels.csv", numLinesToSkip = 1)
  void addXpDataDriven(int xpAdded, int expectedLevel, int expectedXp, String description) {
    Player player = new Player("Marc");
    player.addXp(xpAdded);
    assertEquals(expectedLevel, player.getLevel(), description);
    assertEquals(expectedXp, player.getXp(), description);
  }

  /**
   * Caixa negra - l'experiencia sobrant es conserva entre crides
   * (3 + 3 = 6 -> nivell 2 amb 2 d'xp).
   */
  @Test
  void addXpAccumulatesBetweenCalls() {
    Player player = new Player("Marc");
    player.addXp(3);
    player.addXp(3);
    assertEquals(2, player.getLevel());
    assertEquals(2, player.getXp());
  }

  /**
   * Caixa negra - particio invalida: experiencia negativa (frontera -1).
   */
  @Test
  void addXpNegativeThrows() {
    Player player = new Player("Marc");
    assertThrows(IllegalArgumentException.class, () -> player.addXp(-1));
  }
}
