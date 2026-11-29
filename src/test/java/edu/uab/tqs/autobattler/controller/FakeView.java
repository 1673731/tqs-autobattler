package edu.uab.tqs.autobattler.controller;

import edu.uab.tqs.autobattler.model.Board;
import edu.uab.tqs.autobattler.model.Winner;
import edu.uab.tqs.autobattler.view.GameView;
import java.util.ArrayList;
import java.util.List;

/**
 * Mock object fet a ma que simula la Vista: no mostra res per pantalla,
 * nomes enregistra que se li ha demanat per poder comprovar-ho als tests.
 */
public class FakeView implements GameView {

  private final List<String> messages = new ArrayList<>();
  private Winner lastWinner;
  private int lastHealth = -1;
  private int boardShown = 0;
  private boolean gameOverShown = false;

  @Override
  public void showMessage(String message) {
    messages.add(message);
  }

  @Override
  public void showRoundResult(Winner winner, int playerHealth) {
    lastWinner = winner;
    lastHealth = playerHealth;
  }

  @Override
  public void showBoard(Board board) {
    boardShown++;
  }

  @Override
  public void showGameOver() {
    gameOverShown = true;
  }

  public List<String> getMessages() {
    return messages;
  }

  public Winner getLastWinner() {
    return lastWinner;
  }

  public int getLastHealth() {
    return lastHealth;
  }

  public int getBoardShown() {
    return boardShown;
  }

  public boolean isGameOverShown() {
    return gameOverShown;
  }
}