package org.example.levelset;

import com.comsol.model.Model;
import com.comsol.model.ModelParam;

public class Pdeparam {

    // フィールド
    private final double lParam;
    private final double dt;
    private final double cdf;

    // コンストラクタ
    public Pdeparam(double lParam, double dt, double cdf) {
        this.lParam = lParam;
        this.dt = dt;
        this.cdf = cdf;
    }

    public void setupparameters(Model model) {
        ModelParam parameter = model.param();

        parameter.set("L_param", String.valueOf(this.lParam));
        parameter.set("dt", String.valueOf(this.dt));
        parameter.set("CdF", String.valueOf(this.cdf));

        // 最適化ループで更新したり、初期値として必要なものは直接指定
        parameter.set("LagGv", "0.0"); // ラグランジュ乗数（初期値）
    }

    public void showparam() {
        System.out.println("L_param: " + this.lParam);
        System.out.println("dt: " + this.dt);
        System.out.println("CdF: " + this.cdf);
    }
}