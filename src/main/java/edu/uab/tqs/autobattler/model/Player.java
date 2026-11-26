package edu.uab.tqs.autobattler.model;

/**
 * Jugador: gestiona la vida, l'or, el nivell i l'experiencia.
 *
 * <p>Programacio per contracte: precondicions amb excepcions, postcondicions i invariant
 * amb {@code assert}. Invariant: 0 &lt;= vida &lt;= 100, or &gt;= 0,
 * 1 &lt;= nivell &lt;= MAX_LEVEL, xp &gt;= 0.
 */
public class Player {

  /** Vida inicial del jugador. */
  public static final int INITIAL_HEALTH = 100;
  /** Nivell maxim (= maxim d'unitats al tauler). */
  public static final int MAX_LEVEL = 6;
  /** Interes maxim per ronda. */
  public static final int MAX_INTEREST = 5;

  private final String name;
  private int health;
  private int gold;
  private int level;
  private int xp;

  /**
   * Crea un jugador nou amb els valors inicials.
   *
   * @param name nom del jugador
   * @throws IllegalArgumentException si el nom es null o buit
   */
  public Player(String name) {
    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException("El nom no pot ser buit");
    }
    this.name = name;
    this.health = INITIAL_HEALTH;
    this.gold = 0;
    this.level = 1;
    this.xp = 0;
    assert invariant();
  }

  /**
   * Invariant de classe.
   *
   * @return true si l'estat del jugador es consistent
   */
  private boolean invariant() {
    return health >= 0 && health <= INITIAL_HEALTH
        && gold >= 0
        && level >= 1 && level <= MAX_LEVEL
        && xp >= 0;
  }

  /**
   * Afegeix or al jugador.
   *
   * <p>Precondicio: amount &gt;= 0. Postcondicio: gold = gold_anterior + amount.
   *
   * @param amount quantitat d'or
   * @throws IllegalArgumentException si la quantitat es negativa
   */
  public void addGold(int amount) {
    if (amount < 0) {
      throw new IllegalArgumentException("No es pot afegir or negatiu");
    }
    int previousGold = gold;
    gold += amount;
    assert gold == previousGold + amount;
    assert invariant();
  }

  /**
   * Gasta or (comprar unitats, refrescar la botiga...).
   *
   * <p>Precondicions: amount &gt;= 0 i amount &lt;= gold.
   * Postcondicio: gold = gold_anterior - amount.
   *
   * @param amount quantitat a gastar
   * @throws IllegalArgumentException si la quantitat es negativa
   * @throws IllegalStateException    si no hi ha prou or
   */
  public void spendGold(int amount) {
    if (amount < 0) {
      throw new IllegalArgumentException("No es pot gastar una quantitat negativa");
    }
    if (amount > gold) {
      throw new IllegalStateException("No hi ha prou or");
    }
    int previousGold = gold;
    gold -= amount;
    assert gold == previousGold - amount;
    assert invariant();
  }

  /**
   * Interes que guanya el jugador al final de la ronda: 1 d'or per cada 10 que tingui,
   * amb un maxim de MAX_INTEREST.
   *
   * <p>Postcondicio: 0 &lt;= resultat &lt;= MAX_INTEREST.
   *
   * @return or d'interes
   */
  public int calculateInterest() {
    int interest = Math.min(gold / 10, MAX_INTEREST);
    assert interest >= 0 && interest <= MAX_INTEREST;
    return interest;
  }

  /**
   * Resta vida al jugador quan perd una ronda. La vida mai baixa de 0.
   *
   * <p>Precondicio: amount &gt;= 0. Postcondicio: health = max(0, health_anterior - amount).
   *
   * @param amount vida perduda
   * @throws IllegalArgumentException si el dany es negatiu
   */
  public void takeDamage(int amount) {
    if (amount < 0) {
      throw new IllegalArgumentException("El dany no pot ser negatiu");
    }
    int previousHealth = health;
    health = Math.max(0, health - amount);
    assert health == Math.max(0, previousHealth - amount);
    assert invariant();
  }

  /**
   * Indica si el jugador ha quedat eliminat.
   *
   * @return true si no li queda vida
   */
  public boolean isEliminated() {
    return health <= 0;
  }

  /**
   * Afegeix experiencia al jugador i el puja de nivell tantes vegades com calgui.
   * Per passar del nivell n al n+1 calen n*4 punts. Al nivell maxim l'xp es descarta.
   *
   * <p>Precondicio: amount &gt;= 0.
   * Postcondicio: level &lt;= MAX_LEVEL i, si no es al maxim, xp &lt; xpToNextLevel().
   *
   * @param amount experiencia guanyada
   * @throws IllegalArgumentException si l'experiencia es negativa
   */
  public void addXp(int amount) {
    if (amount < 0) {
      throw new IllegalArgumentException("L'experiencia no pot ser negativa");
    }
    xp += amount;
    // Bucle simple: cada iteracio puja un nivell (com a maxim MAX_LEVEL-1 iteracions).
    // Condicio composta: hi ha prou xp I encara no s'ha arribat al nivell maxim.
    while (xp >= xpToNextLevel() && level < MAX_LEVEL) {
      xp -= xpToNextLevel();
      level++;
    }
    if (level == MAX_LEVEL) {
      xp = 0;
    }
    assert level == MAX_LEVEL || xp < xpToNextLevel();
    assert invariant();
  }

  /**
   * Experiencia necessaria per passar al seguent nivell.
   *
   * @return nivell actual * 4
   */
  public int xpToNextLevel() {
    return level * 4;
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
