package edu.uab.tqs.autobattler.model;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
/**
 * Logica del combat entre dos taulers, incloent-hi les sinergies.
 */
public class Combat {

  public static final int MAX_TURNS = 30;

  private final RandomGenerator random;

  /**
   * Crea el combat amb la font d'aleatorietat indicada.
   *
   * @param random generador aleatori (als tests, un mock)
   */
  public Combat(RandomGenerator random) {
    this.random = random;
  }

  /**
   * Compta quantes unitats hi ha de cada sinergia.
   *
   * @param units unitats a comptar
   * @return mapa sinergia -> nombre d'unitats
   */
  
  public Map<Trait, Integer> countTraits(List<Unit> units) {
    Map<Trait, Integer> counts = new EnumMap<>(Trait.class);
    for (Trait trait : Trait.values()) {
        int count = 0;
        for (Unit unit : units) {
            if (unit.getTrait() == trait) {
                count++;
            }
        }
        counts.put(trait, count);
    }
    assert counts.values().stream().mapToInt(Integer::intValue).sum() == units.size();
    return counts;
  }

  /**
   * Calcula el dany d'un atac
   * Dany base = atac de la unitat.
   * Bonus de sinergia: +20% amb 2-3 unitats, +50% amb 4 o més.
   * Bonus de crític: si ho és, es duplica el dany
   * 
   * @param attacker
   * @param sameTraitCount
   * @param critical
   * 
   * @return dany final
   */

  public int computeDamage(Unit attacker, int sameTraitCount, boolean critical) {
    if (attacker == null || sameTraitCount < 0) {
        throw new IllegalArgumentException("Atacant null o nombre de sinergia negatiu");
    }
    int bonus;
    if (sameTraitCount >= 4) {
        bonus = 50;
    } else if (sameTraitCount >= 2) {
        bonus = 20;
    } else {
        bonus = 0;
    }

    int damage = attacker.getAttack() * (100 + bonus) / 100;
    if (critical) {
        damage *= 2;
    }
    assert damage >= attacker.getAttack();
    return damage;
  }

  /**
   * Simulacio d'un combat entre el tauler del jugador i de l'enemic
   * un numero aleatori decideix qui comença; per torns, cada unitat ataca una unitat enemiga a l'atzar. 
   * acaba quan un bandol es queda sense unitats o a MAX_TURNS (empat).
   * @param playerBoard
   * @param enemyBoard
   * @return guanyador del combat
   * @throws IllegalArgumentException 
   */
  public Winner fight(Board playerBoard, Board enemyBoard) {
    if (playerBoard == null || enemyBoard == null) {
        throw new IllegalArgumentException("Els taulers no poden ser nuls");
    }
    List<Unit> playerUnits = new ArrayList<>(playerBoard.getAliveUnits());
    List<Unit> enemyUnits = new ArrayList<>(enemyBoard.getAliveUnits());
    boolean playerTurn = random.nextInt(2) == 0;
    int turns = 0;

    while (!playerUnits.isEmpty() && !enemyUnits.isEmpty() && turns < MAX_TURNS) {
        List<Unit> attackers = playerTurn ? playerUnits : enemyUnits;
        List<Unit> defenders = playerTurn ? enemyUnits : playerUnits;
        Map<Trait, Integer> traits = countTraits(attackers);

        for (Unit attacker : attackers) {
            if (defenders.isEmpty()) {
                break;
            }
            Unit target = defenders.get(random.nextInt(defenders.size()));
            target.takeDamage(computeDamage(attacker, traits.get(attacker.getTrait()), false));
            if (!target.isAlive()) {
                defenders.remove(target);
            }
        }
        playerTurn = !playerTurn;
        turns++;
    }
    if (enemyUnits.isEmpty() && !playerUnits.isEmpty()) {
        return Winner.PLAYER;
    }   else if (playerUnits.isEmpty() && !enemyUnits.isEmpty()) {
        return Winner.ENEMY;
    }
    return Winner.DRAW;
  }
}