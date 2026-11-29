package edu.uab.tqs.autobattler.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import edu.uab.tqs.autobattler.model.Board;
import edu.uab.tqs.autobattler.model.Combat;
import edu.uab.tqs.autobattler.model.Player;
import edu.uab.tqs.autobattler.model.Trait;
import edu.uab.tqs.autobattler.model.Unit;
import edu.uab.tqs.autobattler.model.Winner;
import org.junit.jupiter.api.Test;
/**
 * Tests del controlador. La Vista es substitueix per FakeView (mock fet a ma)
 * i el Combat per un mock de Mockito, per controlar el resultat de cada ronda.
 */
class GameControllerTest {

  /** Crea una unitat de prova amb el cost indicat. */
  private static Unit unit(int cost) {
    return new Unit("Unitat", cost, 100, 10, Trait.GUERRER);
  }

  // ---------------------------------------------------------------------------
  // placeUnit
  // ---------------------------------------------------------------------------

  /**
   * Caixa negra - particio valida: hi ha or i espai. La unitat es col·loca,
   * es paga i la vista mostra el tauler.
   */
  @Test
  void placeUnitWithGoldAndSpace() {
    Player player = new Player("Jugador");
    player.addGold(10);
    Board board = new Board();
    FakeView view = new FakeView();
    GameController controller = new GameController(player, board, mock(Combat.class), view);
    Unit unit = unit(3);
    assertTrue(controller.placeUnit(unit, 0, 0));
    assertSame(unit, board.getUnitAt(0, 0));
    assertEquals(7, player.getGold());
    assertEquals(1, view.getBoardShown());
  }

  /**
   * Caixa negra
   * el tauler ja te tantes unitats com el nivell 1
   * no es col·loca i la vista mostra un missatge
   */
  @Test
  void placeUnitBoardFul() {
    Player player = new Player("Jugador");
    player.addGold(10);
    Board board = new Board();
    FakeView view = new FakeView();
    GameController controller = new GameController(player, board, mock(Combat.class), view);
    controller.placeUnit(unit(1), 0, 0);
    assertFalse(controller.placeUnit(unit(1), 0, 1));
    assertNull(board.getUnitAt(0, 1));
    assertEquals(1, view.getMessages().size());   
  }

  /**
   * Caixa negra
   * valors limits de l'or = cost 3 es pot comprar
   * amb or = cost -1 no
   */
  @Test
  void placeUnitGoldLimits() {
    Player rich = new Player("Jugador");
    rich.addGold(3);
    GameController ok = new GameController(rich, new Board(), mock(Combat.class), new FakeView());
    assertTrue(ok.placeUnit(unit(3), 0, 0));
    assertEquals(0, rich.getGold());

    Player poor = new Player("Jugador");
    poor.addGold(2);
    FakeView view = new FakeView();
    GameController ko = new GameController(poor, new Board(), mock(Combat.class), view);
    assertFalse(ko.placeUnit(unit(3), 0, 0));
    assertEquals(2, poor.getGold());
    assertEquals(1, view.getMessages().size());
  }

  /**
   * Caixa negra
   * particio invalida: posicio fora del tauler
   */  @Test
  void placeUnitInvalidPosition() {
    Player player = new Player("Jugador");
    player.addGold(10);
    FakeView view = new FakeView();
    GameController controller = new GameController(player, new Board(), mock(Combat.class), view);
    assertFalse(controller.placeUnit(unit(1), 4, 0));
    assertEquals(10, player.getGold());
    assertEquals(1, view.getMessages().size());
  }

  /**
   * Particio el jugador guanya
   * Mock del combat que retorna PLAYER
   */
  @Test
  void playRoundPlayerWins() {
    Player player = new Player ("Jugador");
    Combat combat = mock(Combat.class);
    when(combat.fight(any(), any())).thenReturn(Winner.PLAYER);
    FakeView view = new FakeView();
    GameController controller = new GameController(player, new Board(), combat, view);
    assertEquals(Winner.PLAYER, controller.playRound(new Board()));
    assertEquals(GameController.WIN_GOLD, player.getGold());
    assertEquals(100, player.getHealth());
    assertEquals(Winner.PLAYER, view.getLastWinner());
    assertEquals(100, view.getLastHealth());
  }
  /**
   * Particio el enemic guanya
   */
  @Test void playRoundEnemyWins() {
    Player player = new Player("Jugador");
    Board board = new Board();
    Board enemy = new Board();
    Combat combat = mock(Combat.class);
    when(combat.fight(board, enemy)).thenReturn(Winner.ENEMY);
    GameController controller = new GameController(player, board, combat, new FakeView());
    assertEquals(Winner.ENEMY, controller.playRound(enemy));
    assertEquals(100 - GameController.LOSS_DAMAGE, player.getHealth());
    assertEquals(0, player.getGold());
    verify(combat).fight(board, enemy);
  }
  /**
   * Particio empat
   * no hi ha or extra ni perdua de vida
   */
  void playRoundDraw() {
    Player player = new Player("Jugador");
    Combat combat = mock(Combat.class);
    when(combat.fight(any(), any())).thenReturn(Winner.DRAW);
    GameController controller = new GameController(player, new Board(), combat, new FakeView());
    assertEquals(Winner.DRAW, controller.playRound(new Board()));
    assertEquals(100, player.getHealth());
    assertEquals(0, player.getGold());
  }

  /**
   * Valor limit de la vida: amb 10 de vida, perdre una ronda elimina el jugador;
   * la vista mostra el final de partida i isGameOver passa a true
   */
  @Test
  void playRoundLastLifeEndsGame() {
    Player player = new Player("Jugador");
    player.takeDamage(90);
    Combat combat = mock(Combat.class);
    when(combat.fight(any(), any())).thenReturn(Winner.ENEMY);
    FakeView view = new FakeView();
    GameController controller = new GameController(player, new Board(), combat, view);
    assertFalse(controller.isGameOver());
    controller.playRound(new Board());
    assertTrue(controller.isGameOver());
    assertTrue(view.isGameOverShown());
  }

  /**
   * Despres de la ronda, les unitats del tauler recuperen la vida
   * i el jugador guanya interes i experiencia
   */
  @Test
  void playRoundRestoresUnitsAndGivesInterestAndXp() {
    Player player = new Player("Jugador");
    player.addGold(20);
    Board board = new Board();
    Unit unit = unit(1);
    board.place(unit, 3, 6);
    unit.takeDamage(60);
    Combat combat = mock(Combat.class);
    when(combat.fight(any(), any())).thenReturn(Winner.DRAW);
    GameController controller = new GameController(player, board, combat, new FakeView());
    controller.playRound(new Board());
    assertEquals(100, unit.getHealth());
    assertEquals(22, player.getGold());
    assertEquals(2, player.getXp());
  }
}