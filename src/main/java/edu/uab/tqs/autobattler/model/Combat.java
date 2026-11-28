package edu.uab.tqs.autobattler.model;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Logica del combat entre dos taulers, incloent-hi les sinergies.
 */
public class Combat {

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
   * 
   * @param attacker
   * @param sameTraitCount
   * @param critical
   * 
   * @return dany final
   */

  public int computeDamage(Unit attacker, int sameTraitCount, boolean critical) {
    return attacker.getAttack();
  }
}