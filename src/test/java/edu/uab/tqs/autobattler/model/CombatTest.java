package edu.uab.tqs.autobattler.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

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
  /**
   * Caixa Negra
   * les sinergies sense cap unitat han de valer 0
   */
  @Test
  void countTraitsItsZero() {
    Combat combat = new Combat(new FakeRandomGenerator(0));
    Map<Trait, Integer> counts = combat.countTraits(List.of(unit(Trait.MAG)));
    assertEquals(0, counts.get(Trait.GUERRER));
    assertEquals(1, counts.get(Trait.MAG));
    assertEquals(0, counts.get(Trait.TIRADOR));
  }

  /**
   * Caixa blanca
   * loop testing del bucle de counTriats
   */
  @Test
  void counTraitsLoopTesting() {
    Combat combat = new Combat(new FakeRandomGenerator(0));

    Map<Trait, Integer> none = combat.countTraits(List.of());
    assertEquals(0, none.get(Trait.GUERRER));
    assertEquals(0, none.get(Trait.MAG));
    assertEquals(0, none.get(Trait.TIRADOR));

    assertEquals(1, combat.countTraits(List.of(unit(Trait.TIRADOR))).get(Trait.TIRADOR));
    assertEquals(2, combat.countTraits(List.of(unit(Trait.TIRADOR), unit(Trait.TIRADOR))).get(Trait.TIRADOR));

    List<Unit> five = List.of(unit(Trait.GUERRER), unit(Trait.GUERRER), unit(Trait.GUERRER),
        unit(Trait.GUERRER),unit(Trait.GUERRER));

    Map<Trait, Integer> counts = combat.countTraits(five);
    assertEquals(5, counts.get(Trait.GUERRER));
    assertEquals(0, counts.get(Trait.MAG));
  }

  private static Unit attackerWith(int attack) {
    Unit attacker = mock(Unit.class);
    when(attacker.getAttack()).thenReturn(attack);
    return attacker;
  }

  @Test
  void computeDamageNoBonusNoCritical() {
    Combat combat = new Combat(new FakeRandomGenerator(0));
    assertEquals(10, combat.computeDamage(attackerWith(10),1,false));
  }
}
