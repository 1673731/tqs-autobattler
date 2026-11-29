package edu.uab.tqs.autobattler.view;

import edu.uab.tqs.autobattler.model.Board;
import edu.uab.tqs.autobattler.model.Player;
import edu.uab.tqs.autobattler.model.Unit;
import edu.uab.tqs.autobattler.model.Winner;
import java.util.Scanner;

/**
 * Vista de consola: mostra l'estat del joc i llegeix les opcions de l'usuari.
 */
public class ConsoleView implements GameView {

  private final Scanner scanner = new Scanner(System.in);

  @Override
  public void showMessage(String message) {
    System.out.println(">> " + message);
  }

  @Override
  public void showRoundResult(Winner winner, int playerHealth) {
    String text;
    if (winner == Winner.PLAYER) {
      text = "Has guanyat la ronda!";
    } else if (winner == Winner.ENEMY) {
      text = "Has perdut la ronda...";
    } else {
      text = "Empat.";
    }
    System.out.println(text + " Vida restant: " + playerHealth);
  }

  @Override
  public void showBoard(Board board) {
    for (int row = 0; row < Board.ROWS; row++) {
      StringBuilder line = new StringBuilder();
      for (int col = 0; col < Board.COLS; col++) {
        Unit unit = board.getUnitAt(row, col);
        line.append(unit == null ? "[ . ]" : "[" + unit.getName().charAt(0) + unit.getStars() + " ]");
      }
      System.out.println(line);
    }
  }

  @Override
  public void showGameOver() {
    System.out.println("=== GAME OVER ===");
  }

  /**
   * Mostra l'estat del jugador.
   *
   * @param player jugador
   * @param round  ronda actual
   */
  public void showStatus(Player player, int round) {
    System.out.println();
    System.out.println("Ronda " + round + " | Vida " + player.getHealth() + " | Or " + player.getGold()
        + " | Nivell " + player.getLevel());
  }

  /**
   * Mostra un text i llegeix un enter. Si l'entrada no es un numero, retorna -1.
   *
   * @param prompt text a mostrar
   * @return numero llegit
   */
  public int readInt(String prompt) {
    System.out.print(prompt);
    String line = scanner.nextLine().trim();
    try {
      return Integer.parseInt(line);
    } catch (NumberFormatException e) {
      return -1;
    }
  }
}
