package org.example.material;

import com.comsol.model.*;
import com.comsol.model.physics.PhysicsFeature;

public class Isotropic {

    private final double E;
    private final double NU;

    public Isotropic(double e, double nu) {
        this.E = e;
        this.NU = nu;
    }

    public void setupparameters(Model model) {
        ModelParam parameter = model.param();
        parameter.set("E0", String.valueOf(this.E));
        parameter.set("nu", String.valueOf(this.NU));

        PhysicsFeature solidFeature = model.component("comp1").physics("solid").feature("lemm1");

        // ヤング率をユーザー定義にしてE0割り当て
        solidFeature.set("E_mat", "userdef");
        solidFeature.set("E", "E0");

        // ポアソン比をユーザー定義にしてnu割り当て
        solidFeature.set("nu_mat", "userdef");
        solidFeature.set("nu", "nu");
    }

    public void showparam(String[] args) {
        System.out.println("E:" + this.E);
        System.out.println("NU:" + this.NU);
    }
}