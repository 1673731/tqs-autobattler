package edu.uab.tqs.autobattler.model;

import java.util.ArrayList;
import java.util.List;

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
     * Col·loca una unitat a una casella buida.
     *
     * <p>Precondicions: unit != null, posicio valida i casella buida.
     * Postcondicio: getUnitAt(row, col) == unit.
     *
     * @param unit unitat
     * @param row  fila
     * @param col  columna
     * @throws IllegalArgumentException si la unitat es null o la posicio no es valida
     * @throws IllegalStateException    si la casella ja esta ocupada
     */
    public void place(Unit unit, int row, int col) {
      if (unit == null) {
        throw new IllegalArgumentException("La unitat no pot ser null");
      }
      checkPosition(row, col);
      if (cells[row][col] != null) {
        throw new IllegalStateException("La casella ja esta ocupada");
      }
      cells[row][col] = unit;
      assert cells[row][col] == unit;
    }
  /**
   * Retorna la unitat d'una casella.
   *
   * @param row fila
   * @param col columna
   * @return la unitat, o null si la casella es buida
   * @throws IllegalArgumentException si la posicio no es valida
   */
  public Unit getUnitAt(int row, int col) {
    checkPosition(row, col);
    return cells[row][col];
  }

  /**
   * Treu unitat d'una cassella.
   * 
   * @param row fila
   * @param col columna
   * @return la unitat que hi havia
   * @throws IllegalArgumentException si la posicio no es valida
   */
  public Unit remove(int row, int col) {
    checkPosition(row, col);
    Unit unit= cells[row][col];
    cells[row][col] = null;
    assert cells[row][col] == null;
    return unit;
  }
  /**
   * Precondicio comuna: la posicio ha de ser dins del tauler.
   */
  private void checkPosition(int row, int col) {
    if (!isValidPosition(row, col)) {
      throw new IllegalArgumentException("Posicio fora del tauler: (" + row + ", " + col + ")");
    }
  }

  /**
   * Nombre d'unitats col·locades al tauler.
   * Recorre el tauler 
   *
   * @return nombre d'unitats
   */
  public int countUnits() {
    int count = 0;
    for (int row=0; row < ROWS; row++) {
      for (int col=0; col < COLS; col++) {
        if (cells[row][col] != null) {
          count++;
        }
      }
    }
    assert count >= 0 && count <= ROWS * COLS;
    return count;
  }

  /**
   * Llista de les unitats del tauler, en ordre de fila i columna.
   * 
   * @return llista d'unitats
   */
  public List<Unit> getAliveUnits() {
    List<Unit> result = new ArrayList<>();
    for (int row=0; row < ROWS; row++) {
      for (int col = 0; col < COLS; col++) {
        Unit cell = cells[row][col];
        if (cell != null && cell.isAlive()) {
          result.add(cell);
        }
      }
    }
    assert result.stream().allMatch(Unit::isAlive);
    return result;
  }

  public int getRows() {
    return ROWS;
  }

  public int getCols() {
    return COLS;
  }
}
