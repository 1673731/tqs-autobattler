package edu.uab.tqs.autobattler.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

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

  /**
   * Caixa negra - valors limit i frontera de files (rang [0, 3]) i columnes (rang [0, 6]):
   * -1 i 4 / 7 son fora, 0 i 3 / 6 son dins (les quatre cantonades del tauler).
   *
   * <p>Caixa blanca - decision i condition coverage de la condicio
   * {@code row >= 0 && row < ROWS && col >= 0 && col < COLS}:
   * decisio certa (cantonades) i falsa; cada condicio atomica es fa falsa almenys un cop:
   * row &gt;= 0 (fila -1), row &lt; ROWS (fila 4), col &gt;= 0 (col -1), col &lt; COLS (col 7).
   */
  @ParameterizedTest(name = "({0}, {1}) -> {2}")
  @CsvSource({
      "0, 0, true",
      "0, 6, true",
      "3, 0, true",
      "3, 6, true",
      "-1, 3, false",
      "4, 3, false",
      "2, -1, false",
      "2, 7, false",
      "-5, 20, false"
  })
  void isValidPositionLimitsAndConditionCoverage(int row, int col, boolean expected) {
    Board board = new Board();
    assertEquals(expected, board.isValidPosition(row, col));
  }

  // ---------------------------------------------------------------------------
  // place / getUnitAt
  // ---------------------------------------------------------------------------

  /** Crea una unitat de prova. */
  private static Unit knight() {
    return new Unit("Cavaller", 1, 100, 10, Trait.GUERRER);
  }

  /**
   * Caixa negra - particio valida: col·locar una unitat en una casella buida i valida.
   */
  @Test
  void placeUnitInEmptyCell() {
    Board board = new Board();
    Unit unit = knight();
    board.place(unit, 1, 2);
    assertSame(unit, board.getUnitAt(1, 2));
  }

  /**
   * Caixa negra - valor limit: col·locar a les cantonades oposades (0,0) i (3,6).
   */
  @Test
  void placeOnCornerLimits() {
    Board board = new Board();
    Unit a = knight();
    Unit b = knight();
    board.place(a, 0, 0);
    board.place(b, 3, 6);
    assertSame(a, board.getUnitAt(0, 0));
    assertSame(b, board.getUnitAt(3, 6));
  }

  /**
   * Caixa negra - particio invalida: posicions fora del tauler (fronteres -1 i 4/7).
   * Es llança IllegalArgumentException en lloc d'ArrayIndexOutOfBoundsException.
   */
  @ParameterizedTest
  @CsvSource({"-1, 0", "4, 0", "0, -1", "0, 7"})
  void placeOutOfBoardThrows(int row, int col) {
    Board board = new Board();
    assertThrows(IllegalArgumentException.class, () -> board.place(knight(), row, col));
    assertThrows(IllegalArgumentException.class, () -> board.getUnitAt(row, col));
  }

  /**
   * Caixa negra - particio invalida: casella ja ocupada. La unitat original es manté.
   */
  @Test
  void placeOnOccupiedCellThrows() {
    Board board = new Board();
    Unit first = knight();
    board.place(first, 1, 1);
    assertThrows(IllegalStateException.class, () -> board.place(knight(), 1, 1));
    assertSame(first, board.getUnitAt(1, 1));
  }

  /**
   * Caixa negra - particio invalida: unitat null.
   */
  @Test
  void placeNullUnitThrows() {
    Board board = new Board();
    assertThrows(IllegalArgumentException.class, () -> board.place(null, 1, 1));
  }

  /**
   * Caixa negra - una casella valida sense unitat retorna null.
   */
  @Test
  void getUnitAtEmptyCellReturnsNull() {
    Board board = new Board();
    assertNull(board.getUnitAt(2, 2));
  }

  @Test
  void removeUnitFromOccupiedCell() {
    Board board = new Board();
    Unit unit = knight();
    board.place(unit, 2,4);
    Unit removed = board.remove(2, 4);
    assertSame(unit, removed);
    assertNull(board.getUnitAt(2,4));
  }
  /**
   * Caixa negra - particio "casella buida": treure d'una casella valida sense unitat
   * retorna null i no canvia res.
   */
  @Test
  void removeFromEmptyCellReturnsNull() {
    Board board = new Board();
    assertNull(board.remove(0,0));
    assertEquals(0, board.countUnits());
  }
  /**
   * Caixa negra - particio invalida: posicions fora del tauler (fronteres -1 i 4/7).
   */
  @ParameterizedTest 
  @CsvSource ({"-1,0" , "4,0" , "0, -1" , "0, 7"})
  void removeOutOfBoardThrows(int row, int col) {
    Board board = new Board();
    assertThrows(IllegalArgumentException.class, () -> board.remove(row, col));
  }

  /**
   * Caixa negra - despres de treure una unitat, la casella es pot tornar a ocupar.
   */
  @Test void removeThenPlaceAgain() {
    Board board = new Board();
    board.place(knight(), 1, 1);
    board.remove(1, 1);
    Unit other = knight();
    board.place(other,1,1);
    assertSame(other, board.getUnitAt(1,1));
  }  
  /**
   * Caixa negra - particio "algunes unitats": compta les unitats col·locades.
   */
  @Test
  void countUnitsAfterPlacingTwo() {
    Board board = new Board();
    board.place(knight(),0,0);
    board.place(knight(), 2, 5);
    assertEquals(2, board.countUnits());
  }
}
