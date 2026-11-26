package edu.uab.tqs.autobattler.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Tests de la classe Board (tauler de 4 files x 7 columnes).
 */
class BoardTest {

  // ---------------------------------------------------------------------------
  // Constructor / isValidPosition
  // ---------------------------------------------------------------------------

  /**
   * Caixa negra - un tauler nou te 4 files, 7 columnes i cap unitat.
   */
  @Test
  void constructorEmptyBoard() {
    Board board = new Board();
    assertEquals(4, board.getRows());
    assertEquals(7, board.getCols());
    assertEquals(0, board.countUnits());
  }

  /**
   * Caixa negra - particio valida: una posicio de l'interior del tauler.
   */
  @Test
  void isValidPositionInsideBoard() {
    Board board = new Board();
    assertTrue(board.isValidPosition(2, 3));
  }
}
