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
    Player player = new Player("Marc");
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
}