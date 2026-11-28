package edu.uab.tqs.autobattler.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class CombatTest {

    private static Unit unit(Trait trait) {
        return new Unit("Unitat",1,100,10,trait);
    }
}