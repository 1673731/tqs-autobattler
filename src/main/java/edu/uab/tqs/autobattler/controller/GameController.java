package edu.uab.tqs.autobattler.controller;

import edu.uab.tqs.autobattler.model.Board;
import edu.uab.tqs.autobattler.model.Combat;
import edu.uab.tqs.autobattler.model.Player;
import edu.uab.tqs.autobattler.model.Unit;
import edu.uab.tqs.autobattler.view.GameView;

/**
 * Controlador: coordina el Model (jugador, tauler, combat) i la Vista.
 */
public class GameController {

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
    player.spendGold(unit.getCost());
    board.place(unit, row, col);
    view.showBoard(board);
    return true;
  }
}