package edu.uab.tqs.autobattler.model;

/**
 * Jugador: gestiona la vida, l'or, el nivell i l'experiencia.
 */
public class Player {

  /** Vida inicial del jugador. */
  public static final int INITIAL_HEALTH = 100;

  private final String name;
  private int health;
  private int gold;
  private int level;
  private int xp;

  /**
   * Crea un jugador nou amb els valors inicials.
   *
   * @param name nom del jugador
   */
  public Player(String name) {
    this.name = name;
    this.health = INITIAL_HEALTH;
    this.gold = 0;
    this.level = 1;
    this.xp = 0;
  }

  /**
   * Afegeix or al jugador.
   *
   * @param amount quantitat d'or
   */
  public void addGold(int amount) {
    gold += amount;
  }

  public String getName() {
    return name;
  }

  public int getHealth() {
    return health;
  }

  public int getGold() {
    return gold;
  }

  public int getLevel() {
    return level;
  }

  public int getXp() {
    return xp;
  }
}
