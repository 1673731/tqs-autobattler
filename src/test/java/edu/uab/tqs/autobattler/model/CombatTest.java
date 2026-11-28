package edu.uab.tqs.autobattler.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class CombatTest {

    private static Unit unit(Trait trait) {
        return new Unit("Unitat",1,100,10,trait);
    }

     /**
   * Caixa negra - particio "sinergies barrejades": compta quantes unitats hi ha de cada tipus.
   */
  @Test
  void countTraitsMixedUnits() {
    Combat combat = new Combat(new FakeRandomGenerator(0));
    List<Unit> units = List.of(unit(Trait.GUERRER), unit(Trait.MAG), unit(Trait.GUERRER));
    Map<Trait, Integer> counts = combat.countTraits(units);
    assertEquals(2, counts.get(Trait.GUERRER));
    assertEquals(1, counts.get(Trait.MAG));
  }
}
