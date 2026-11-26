package edu.uab.tqs.autobattler.model;

/**
 * Tauler on el jugador col·loca les seves unitats (4 files x 7 columnes).
 */
public class Board {

  /** Nombre de files del tauler. */
  public static final int ROWS = 4;
  /** Nombre de columnes del tauler. */
  public static final int COLS = 7;

  private final Unit[][] cells;

  /**
   * Crea un tauler buit.
   */
  public Board() {
    cells = new Unit[ROWS][COLS];
  }

  /**
   * Indica si una posicio es dins del tauler: fila en [0, ROWS) i columna en [0, COLS).
   *
   * @param row fila
   * @param col columna
   * @return true si la posicio es valida
   */
  public boolean isValidPosition(int row, int col) {
    return row >= 0 && row < ROWS && col >= 0 && col < COLS;
  }

  /**
   * Col·loca una unitat a una casella.
   *
   * @param unit unitat
   * @param row  fila
   * @param col  columna
   */
  public void place(Unit unit, int row, int col) {
    cells[row][col] = unit;
  }

  /**
   * Retorna la unitat d'una casella.
   *
   * @param row fila
   * @param col columna
   * @return la unitat, o null si la casella es buida
   */
  public Unit getUnitAt(int row, int col) {
    return cells[row][col];
  }

  /**
   * Nombre d'unitats col·locades al tauler.
   * Versio inicial (TDD "fake it").
   *
   * @return nombre d'unitats
   */
  public int countUnits() {
    return 0;
  }

  public int getRows() {
    return ROWS;
  }

  public int getCols() {
    return COLS;
  }
}
