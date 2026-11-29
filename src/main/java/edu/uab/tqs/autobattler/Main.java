package edu.uab.tqs.autobattler;

import edu.uab.tqs.autobattler.controller.GameController;
import edu.uab.tqs.autobattler.model.Board;
import edu.uab.tqs.autobattler.model.Combat;
import edu.uab.tqs.autobattler.model.JavaRandomGenerator;
import edu.uab.tqs.autobattler.model.Player;
import edu.uab.tqs.autobattler.model.Trait;
import edu.uab.tqs.autobattler.model.Unit;
import edu.uab.tqs.autobattler.view.ConsoleView;

/**
 * Punt d'entrada: crea el Model, la Vista i el Controlador i executa el bucle del joc.
 */
public final class Main {

  private Main() {
  }

  /**
   * Arrenca el joc.
   *
   * @param args no s'utilitzen
   */
  public static void main(String[] args) {
    ConsoleView view = new ConsoleView();
    Player player = new Player("Jugador");
    player.addGold(10);
    Board board = new Board();
    GameController controller = new GameController(player, board,
        new Combat(new JavaRandomGenerator()), view);
    int round = 1;
    boolean exit = false;
    while (!controller.isGameOver() && !exit) {
      view.showStatus(player, round);
      view.showBoard(board);
      int option = view.readInt("1) Comprar unitat  2) Lluitar  3) Sortir: ");
      if (option == 1) {
        buyUnit(view, controller);
      } else if (option == 2) {
        controller.playRound(createEnemy(round));
        round++;
      } else if (option == 3) {
        exit = true;
      }
    }
    view.showMessage("Fins aviat!");
  }

  /** Mostra les unitats disponibles i en compra una. */
  private static void buyUnit(ConsoleView view, GameController controller) {
    view.showMessage("1) Cavaller (3 or)  2) Maga (3 or)  3) Arquer (2 or)  4) Gegant (5 or)");
    int choice = view.readInt("Unitat: ");
    Unit unit = createUnit(choice);
    if (unit == null) {
      view.showMessage("Opcio no valida");
      return;
    }
    int row = view.readInt("Fila (0-3): ");
    int col = view.readInt("Columna (0-6): ");
    controller.placeUnit(unit, row, col);
  }

  /** Crea una unitat del cataleg. */
  private static Unit createUnit(int choice) {
    switch (choice) {
      case 1:
        return new Unit("Cavaller", 3, 120, 15, Trait.GUERRER);
      case 2:
        return new Unit("Maga", 3, 70, 25, Trait.MAG);
      case 3:
        return new Unit("Arquer", 2, 80, 18, Trait.TIRADOR);
      case 4:
        return new Unit("Gegant", 5, 200, 20, Trait.GUERRER);
      default:
        return null;
    }
  }

  /** Crea el tauler enemic: cada ronda hi ha mes unitats i mes fortes. */
  private static Board createEnemy(int round) {
    Board enemy = new Board();
    int units = Math.min(round, Board.COLS);
    for (int col = 0; col < units; col++) {
      enemy.place(new Unit("Enemic", 1, 50 + 10 * round, 8 + 2 * round, Trait.GUERRER), 0, col);
    }
    return enemy;
  }
}
