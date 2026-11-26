package edu.uab.tqs.autobattler.model;

/**
 * Unitat (campio) que el jugador compra a la botiga i col·loca al tauler.
 */
public class Unit {

  private final String name;
  private final int cost;
  private final int maxHealth;
  private final int attack;
  private final Trait trait;
  private final int stars;
  private final int health;

  /**
   * Crea una unitat nova d'1 estrella amb la vida al maxim.
   *
   * @param name      nom de la unitat
   * @param cost      cost en or a la botiga
   * @param maxHealth vida maxima
   * @param attack    dany que fa per atac
   * @param trait     sinergia de la unitat
   */
  public Unit(String name, int cost, int maxHealth, int attack, Trait trait) {
    this.name = name;
    this.cost = cost;
    this.maxHealth = maxHealth;
    this.attack = attack;
    this.trait = trait;
    this.stars = 1;
    this.health = maxHealth;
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
