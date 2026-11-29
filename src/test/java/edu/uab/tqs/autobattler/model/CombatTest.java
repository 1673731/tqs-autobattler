package edu.uab.tqs.autobattler.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;


class CombatTest {

    private static Unit unit(Trait trait) {
        return new Unit("Unitat",1,100,10,trait);
    }

     /**
   * Caixa negra - particio "sinergies barrejades": compta quantes unitats hi ha de cada tipus.
   */
  @Test
  void countTraitsMixedUnits() {
    Combat combat = new Combat(new FakeRandomGenerator(0));
    List<Unit> units = List.of(unit(Trait.GUERRER), unit(Trait.MAG), unit(Trait.GUERRER));
    Map<Trait, Integer> counts = combat.countTraits(units);
    assertEquals(2, counts.get(Trait.GUERRER));
    assertEquals(1, counts.get(Trait.MAG));
  }
  /**
   * Caixa Negra
   * les sinergies sense cap unitat han de valer 0
   */
  @Test
  void countTraitsItsZero() {
    Combat combat = new Combat(new FakeRandomGenerator(0));
    Map<Trait, Integer> counts = combat.countTraits(List.of(unit(Trait.MAG)));
    assertEquals(0, counts.get(Trait.GUERRER));
    assertEquals(1, counts.get(Trait.MAG));
    assertEquals(0, counts.get(Trait.TIRADOR));
  }

  /**
   * Caixa blanca
   * loop testing del bucle de counTriats
   */
  @Test
  void counTraitsLoopTesting() {
    Combat combat = new Combat(new FakeRandomGenerator(0));

    Map<Trait, Integer> none = combat.countTraits(List.of());
    assertEquals(0, none.get(Trait.GUERRER));
    assertEquals(0, none.get(Trait.MAG));
    assertEquals(0, none.get(Trait.TIRADOR));

    assertEquals(1, combat.countTraits(List.of(unit(Trait.TIRADOR))).get(Trait.TIRADOR));
    assertEquals(2, combat.countTraits(List.of(unit(Trait.TIRADOR), unit(Trait.TIRADOR))).get(Trait.TIRADOR));

    List<Unit> five = List.of(unit(Trait.GUERRER), unit(Trait.GUERRER), unit(Trait.GUERRER),
        unit(Trait.GUERRER),unit(Trait.GUERRER));

    Map<Trait, Integer> counts = combat.countTraits(five);
    assertEquals(5, counts.get(Trait.GUERRER));
    assertEquals(0, counts.get(Trait.MAG));
  }

  private static Unit attackerWith(int attack) {
    Unit attacker = mock(Unit.class);
    when(attacker.getAttack()).thenReturn(attack);
    return attacker;
  }

  @Test
  void computeDamageNoBonusNoCritical() {
    Combat combat = new Combat(new FakeRandomGenerator(0));
    assertEquals(10, combat.computeDamage(attackerWith(10),1,false));
  }

  /**
   * Caixa negra - PAIRWISE TESTING de computeDamage.
   * Parametres i valors (una particio representativa de cadascun):
   *   - atac: 10 (1 estrella), 20 (2 estrelles), 40 (3 estrelles)
   *   - sinergia: 1 (sense bonus), 3 (+20%), 4 (+50%)
   *   - critic: false, true (x2)
   * Totes les combinacions serien 3 x 3 x 2 = 18 casos; amb pairwise n'hi ha prou amb 9,
   * perque cada parella de valors de dos parametres apareix almenys en un cas.
   */
  @ParameterizedTest(name = "atac={0}, sinergia={3}, critic={2} -> {3}")
  @CsvSource({
    "10, 1, false, 10",
    "10, 3, true,  24",
    "10, 4, false, 15",
    "20, 1, true,  40",
    "20, 3, false, 24",
    "20, 4, true,  60",
    "40, 1, false, 40",
    "40, 3, true,  96",
    "40, 4, false, 60"
  })
  void computeDamagePairwise(int attack, int traitCount, boolean critical, int expected) {
    Combat combat = new Combat(new FakeRandomGenerator(0));
    assertEquals(expected, combat.computeDamage(attackerWith(attack), traitCount, critical));
  }

  /**
   * Caixa negra
   * valors limits del nombre d'unitats de la sinergia
   * - 0 i 1 sense bonus
   * - 2 primer valor amb 20%
   * - 3 ultim valor amb 20%
   * - 4 primer valor amb 50%
   */
  @ParameterizedTest(name = "sinergia={0} -> {1}")
  @CsvSource({"0,100", "1,100", "2,120", "3,120", "4,150", "6,150"})
  void computeDamageTraitLimts(int traitCount, int expected) {
    Combat combat = new Combat(new FakeRandomGenerator(0));
    assertEquals(expected, combat.computeDamage(attackerWith(100), traitCount, false));
  }

  /**
   * Caixa negra
   * particions invalides: atacant null i nombre de sinergia negatiu
   */
  @Test
  void computeDamageInvalidArgThrow() {
    Combat combat = new Combat(new FakeRandomGenerator(0));
    assertThrows(IllegalArgumentException.class, () -> combat.computeDamage(null, 1, false));
    assertThrows(IllegalArgumentException.class, () -> combat.computeDamage(attackerWith(10), -1, false));
  }

  /** Crea un tauler amb unitats a la fila 0 */
  private static Board boardWith(int... attackHealthPairs) {
    Board board = new Board();
    for (int i = 0; i < attackHealthPairs.length; i+=2) {
      board.place(new Unit ("Unitat", 1, attackHealthPairs[i + 1], attackHealthPairs[i], Trait.GUERRER), 0, i / 2);
    }
    return board;
  }

  /**
   * Caixa negra
   * particio "el jugador més fort"
   * el jugador comença (aleatori = 0), mata a l'unica unitat enemiga d'un cop i guanya.
   * Mock object: FakeRandomGenerator retorna sempre 0;
   */
  @Test void fightStrongerPlayerWins() {
    Combat combat = new Combat(new FakeRandomGenerator(0));
    Board player = boardWith(100, 100);
    Board enemy = boardWith(10, 50);
    assertEquals(Winner.PLAYER, combat.fight(player, enemy));

  }

  /**
   * Path coverage
   * cami comença l'enemic i guanya
   * el mock retorna 1 a la primera crida i 0 a la segona
   */
  @Test
  void fightEnemyStartsAndWin() {
    FakeRandomGenerator random = new FakeRandomGenerator(1, 0);
    Combat combat = new Combat(random);
    Board player = boardWith(10,50);
    Board enemy = boardWith(100,100);
    assertEquals(Winner.ENEMY, combat.fight(player, enemy));
    assertEquals(2, random.getReceivedBounds().get(0));
  }

    /**
   * Path coverage
   * cami el bucle no comença
   * el'enemic no te unitats, el jugador guanya
   * no hi ha cap retorn
   */
  @Test
  void fightEmptyEnemyBoardPlayerWinsWithoutTurns() {
    FakeRandomGenerator random = new FakeRandomGenerator(0);
    Combat combat = new Combat(random);
    assertEquals(Winner.PLAYER, combat.fight(boardWith(10, 50), new Board()));
    assertEquals(1, random.getCallCount());
  }
   /**
   * Path coverage 
   * cami empat sense unitats: tots dos taulers buits.
   */
  @Test
  void fightBothBoardsEmptyIsDraw() {
    Combat combat = new Combat(new FakeRandomGenerator(0));
    assertEquals(Winner.DRAW, combat.fight(new Board(), new Board()));
  }

  /**
   * Path coverage / loop testing
   * cami s'arriba al maxim de torns: unitats amb atac 0
   * no es poden matar, el bucle extern fa exactament MAX_TURNS iteracions i hi ha empat.
   * crides al generador: 1 (qui comença) + 1 per torn = MAX_TURNS + 1.
   * timeout: si el bucle no tingues limit, el test fallaria en lloc de penjar-se.
   */
  @Test
  @Timeout(value = 2, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void fightReachesMaxTurnsIsDraw() {
    FakeRandomGenerator random = new FakeRandomGenerator(0);
    Combat combat = new Combat(random);
    assertEquals(Winner.DRAW, combat.fight(boardWith(0, 50), boardWith(0, 50)));
    assertEquals(Combat.MAX_TURNS + 1, random.getCallCount());
  }

  /**
   * Path coverage
   * cami amb break: el jugador te dues unitats; la primera mata l'enemic
   * i la segona ja no te objectiu (el bucle intern s'atura).
   */
  @Test
  void fightSecondAttackerHasNoTarget() {
    FakeRandomGenerator random = new FakeRandomGenerator(0);
    Combat combat = new Combat(random);
    assertEquals(Winner.PLAYER, combat.fight(boardWith(100, 100, 100, 100), boardWith(10, 50)));
    assertEquals(2, random.getCallCount());
  }

  /**
   * Mock object de Board: el combat nomes necessita getAliveUnits().
   * es verifica que el combat consulta les unitats vives de tots dos taulers.
   */
  @Test
  void fightUsesAliveUnitsOfBothBoards() {
    Board player = mock(Board.class);
    Board enemy = mock(Board.class);
    when(player.getAliveUnits()).thenReturn(List.of(new Unit("A", 1, 100, 100, Trait.MAG)));
    when(enemy.getAliveUnits()).thenReturn(List.of(new Unit("B", 1, 50, 10, Trait.MAG)));
    Combat combat = new Combat(new FakeRandomGenerator(0));
    assertEquals(Winner.PLAYER, combat.fight(player, enemy));
    verify(player).getAliveUnits();
    verify(enemy).getAliveUnits();
  }

  /**
   * Caixa negra
   * particions invalides: taulers null.
   */
  @Test
  void fightNullBoardsThrow() {
    Combat combat = new Combat(new FakeRandomGenerator(0));
    assertThrows(IllegalArgumentException.class, () -> combat.fight(null, new Board()));
    assertThrows(IllegalArgumentException.class, () -> combat.fight(new Board(), null));
  }
}
