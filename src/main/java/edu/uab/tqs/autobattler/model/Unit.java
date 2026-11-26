package edu.uab.tqs.autobattler.model;

/**
 * Unitat (campio) que el jugador compra a la botiga i col·loca al tauler.
 *
 * <p>Programacio per contracte:
 * <ul>
 *   <li>Precondicions: es comproven amb excepcions (IllegalArgumentException /
 *       IllegalStateException) perque poden venir de dades incorrectes.</li>
 *   <li>Postcondicions i invariant: es comproven amb {@code assert} (actius amb -ea als tests).</li>
 *   <li>Invariant de classe: 1 &lt;= cost &lt;= 5, 1 &lt;= estrelles &lt;= 3,
 *       0 &lt;= vida &lt;= vidaMaxima, atac &gt;= 0.</li>
 * </ul>
 */
public class Unit {

  /** Cost minim d'una unitat a la botiga. */
  public static final int MIN_COST = 1;
  /** Cost maxim d'una unitat a la botiga. */
  public static final int MAX_COST = 5;
  /** Nombre maxim d'estrelles d'una unitat. */
  public static final int MAX_STARS = 3;

  private final String name;
  private final int cost;
  private int maxHealth;
  private int attack;
  private final Trait trait;
  private int stars;
  private int health;

  /**
   * Crea una unitat nova d'1 estrella amb la vida al maxim.
   *
   * @param name      nom de la unitat
   * @param cost      cost en or a la botiga
   * @param maxHealth vida maxima
   * @param attack    dany que fa per atac
   * @param trait     sinergia de la unitat
   * @throws IllegalArgumentException si no es compleix alguna precondicio
   */
  public Unit(String name, int cost, int maxHealth, int attack, Trait trait) {
    // Precondicions
    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException("El nom no pot ser buit");
    }
    if (cost < MIN_COST || cost > MAX_COST) {
      throw new IllegalArgumentException("El cost ha d'estar entre " + MIN_COST + " i " + MAX_COST);
    }
    if (maxHealth <= 0) {
      throw new IllegalArgumentException("La vida maxima ha de ser positiva");
    }
    if (attack < 0) {
      throw new IllegalArgumentException("L'atac no pot ser negatiu");
    }
    if (trait == null) {
      throw new IllegalArgumentException("La sinergia no pot ser null");
    }
    this.name = name;
    this.cost = cost;
    this.maxHealth = maxHealth;
    this.attack = attack;
    this.trait = trait;
    this.stars = 1;
    this.health = maxHealth;
    // Postcondicio: la unitat neix amb 1 estrella i la vida al maxim
    assert this.stars == 1 && this.health == this.maxHealth;
    assert invariant();
  }

  /**
   * Invariant de classe: s'ha de complir despres de qualsevol operacio publica.
   *
   * @return true si l'estat de la unitat es consistent
   */
  private boolean invariant() {
    return cost >= MIN_COST && cost <= MAX_COST
        && stars >= 1 && stars <= MAX_STARS
        && health >= 0 && health <= maxHealth
        && attack >= 0;
  }

  /**
   * Resta vida a la unitat. La vida mai baixa de 0.
   *
   * <p>Precondicio: amount &gt;= 0.
   * Postcondicio: health == max(0, health_anterior - amount).
   *
   * @param amount dany rebut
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
   * Indica si la unitat segueix viva (vida estrictament positiva).
   *
   * @return true si health &gt; 0
   */
  public boolean isAlive() {
    return health > 0;
  }

  /**
   * Puja la unitat d'estrella: duplica la vida maxima i l'atac i recupera tota la vida.
   *
   * <p>Precondicio: stars &lt; MAX_STARS.
   * Postcondicio: stars = stars_anterior + 1 i health == maxHealth.
   *
   * @throws IllegalStateException si la unitat ja te el maxim d'estrelles
   */
  public void upgrade() {
    if (stars >= MAX_STARS) {
      throw new IllegalStateException("La unitat ja te " + MAX_STARS + " estrelles");
    }
    int previousStars = stars;
    stars++;
    maxHealth *= 2;
    attack *= 2;
    health = maxHealth;
    assert stars == previousStars + 1 && health == maxHealth;
    assert invariant();
  }

  /**
   * Recupera tota la vida (s'utilitza al final de cada ronda de combat).
   *
   * <p>Postcondicio: health == maxHealth i la unitat esta viva.
   */
  public void restoreHealth() {
    health = maxHealth;
    assert health == maxHealth && isAlive();
    assert invariant();
  }

  /**
   * Or que s'obte en vendre la unitat: cost * 3^(estrelles - 1),
   * perque una unitat de n estrelles equival a 3 unitats de n-1 estrelles.
   *
   * @return valor de venda
   */
  public int getSellValue() {
    int value = cost;
    // Bucle simple: s'executa stars-1 vegades (entre 0 i 2)
    for (int i = 1; i < stars; i++) {
      value *= 3;
    }
    return value;
  }

  public String getName() {
    return name;
  }

  public int getCost() {
    return cost;
  }

  public int getMaxHealth() {
    return maxHealth;
  }

  public int getHealth() {
    return health;
  }

  public int getAttack() {
    return attack;
  }

  public Trait getTrait() {
    return trait;
  }

  public int getStars() {
    return stars;
  }
}
