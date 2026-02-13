package org.example.material;

import com.comsol.model.*;

public class Isotropic {

    private final double E;
    private final double NU;

    public Isotropic(double e, double nu){
        this.E = e;
        this.NU = nu;
    }

    public void setupparameters(Model model) {
        ModelParam parameter  = model.param();
        parameter.set("E0", String.valueOf(this.E));
        parameter.set("nu", String.valueOf(this.NU));
    }

    public void showparam(String[] args){
        System.out.println("E:" + this.E);
        System.out.println("NU:" + this.NU);
    }
}