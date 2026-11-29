package edu.uab.tqs.autobattler.controller;

import edu.uab.tqs.autobattler.model.Board;
import edu.uab.tqs.autobattler.model.Combat;
import edu.uab.tqs.autobattler.model.Player;
import edu.uab.tqs.autobattler.model.Unit;
import edu.uab.tqs.autobattler.view.GameView;
import edu.uab.tqs.autobattler.model.Winner;

/**
 * Controlador: coordina el Model (jugador, tauler, combat) i la Vista.
 */
public class GameController {

/** Vida que perd el jugador quan perd una ronda. */
  public static final int LOSS_DAMAGE = 10;
  /** Or que guanya el jugador quan guanya una ronda. */
  public static final int WIN_GOLD = 5;

  private final Player player;
  private final Board board;
  private final Combat combat;
  private final GameView view;

  /**
   * Crea el controlador.
   *
   * @param player jugador
   * @param board  tauler del jugador
   * @param combat logica de combat
   * @param view   vista
   */
  public GameController(Player player, Board board, Combat combat, GameView view) {
    this.player = player;
    this.board = board;
    this.combat = combat;
    this.view = view;
  }

  /**
   * Compra una unitat i la col·loca al tauler.
   *
   * @param unit unitat a comprar
   * @param row  fila
   * @param col  columna
   * @return true si s'ha col·locat
   */
  public boolean placeUnit(Unit unit, int row, int col) {
    if (board.countUnits() >= player.getLevel()) {
        view.showMessage("Tauler ple: puja de nivell per tenir mes unitats");
        return false;
    }
    if (player.getGold() < unit.getCost()) {
        view.showMessage("No tens prou or");
        return false;
    }
    if (!board.isValidPosition(row, col) || board.getUnitAt(row, col) != null) {
        view.showMessage("Posicio no valida");
        return false;
    }
    player.spendGold(unit.getCost());
    board.place(unit, row, col);
    view.showBoard(board);
    return true;
  }

  /**
   * Juga una ronda contras un tauler enemic
   * 
   * @param enemyBoard
   * @return guanyador de la ronda
   */
  public Winner playRound(Board enemyBoard) {
    Winner winner = combat.fight(board, enemyBoard);
    if (winner == Winner.PLAYER) {
        player.addGold(WIN_GOLD);
    } else if (winner == Winner.ENEMY) {
        player.takeDamage(LOSS_DAMAGE);
    }
    player.addGold(player.calculateInterest());
    player.addXp(2);
    restoreUnits();
    view.showRoundResult(winner, player.getHealth());
    if (player.isEliminated()) {
        view.showGameOver();
    }
    return winner;
  }

  /** Recupera vida de totes les unitats del tauler */
  private void restoreUnits() {
    for (int row = 0; row < Board.ROWS; row++) {
        for (int col = 0; col < Board.COLS; col++) {
            Unit unit = board.getUnitAt(row, col);
            if (unit != null) {
                unit.restoreHealth();
            }
        }
    }
  }

  /**
   * Indica si la partida ha acabat
   * 
   * @return true si s'ha acabat
   */
  public boolean isGameOver() {
    return player.isEliminated();
  }
}