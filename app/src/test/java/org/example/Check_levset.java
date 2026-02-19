package org.example;

import org.example.material.Isotropic;
import org.example.levelset.Levelsetparam;
import org.junit.jupiter.api.Test;

public class Check_levset {

    @Test
    public void check_levset() {
        Levelsetparam lev = new Levelsetparam(0.001, 0.5, 1.0E-4);
        lev.showparam(new String[] {});
    }
}