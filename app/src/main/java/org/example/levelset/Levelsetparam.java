package org.example.levelset;

import com.comsol.model.Model;
import com.comsol.model.ModelParam;

public class Levelsetparam {
    private final double matd;
    private final double matw;
    private final double tau;

    public Levelsetparam(double md, double mw, double tu) {
        this.matd = md;
        this.matw = mw;
        this.tau = tu;
    }

    public void setupparameters(Model model) {
        ModelParam parameter = model.param();
        parameter.set("matd", String.valueOf(this.matd));
        parameter.set("matw", String.valueOf(this.matw));
        parameter.set("tau", String.valueOf(this.tau));
    }

    public void showparam(String[] args) {
        System.out.println("matd:" + this.matd);
        System.out.println("matw:" + this.matw);
        System.out.println("tau:" + this.tau);
    }

}
