package edu.uab.tqs.autobattler.view;

import edu.uab.tqs.autobattler.model.Board;
import edu.uab.tqs.autobattler.model.Winner;

/**
 * Vista del joc
 */
public interface GameView {

  /** Mostra un missatge a l'usuari. */
  void showMessage(String message);

  /** Mostra el resultat d'una ronda i la vida que li queda al jugador. */
  void showRoundResult(Winner winner, int playerHealth);

  /** Mostra el tauler. */
  void showBoard(Board board);

  /** Indica que la partida s'ha acabat. */
  void showGameOver();
}