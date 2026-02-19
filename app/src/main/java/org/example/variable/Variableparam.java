package org.example.variable;

import com.comsol.model.Model;

public class Variableparam {

    // フィールド
    // ポアソン比に依存する係数
    private static final String EXPR_A2 = "15*(1-root.nu)/(2*(1+root.nu)*(7-5*root.nu))";
    private static final String EXPR_A1 = "(-3*(1-root.nu)/(2*(1+root.nu)*(7-5*root.nu)))*((1-14*root.nu+15*root.nu^2)/(1-2*root.nu)^2)";

    // 特性関数
    private static final String EXPR_CHI = "(0.5+phi_old/root.matw*(15/16-phi_old^2/root.matw^2*(5/8-3/16*phi_old^2/root.matw^2)))*(phi_old>=-root.matw)*(phi_old<=root.matw)+1*(phi_old>root.matw)";

    // 物理プロパティ用
    private static final String EXPR_CHI_P = "(1-root.matd)*chi+root.matd";
    private static final String EXPR_CHI_V = "(0.5+phi_old*(15/16-phi_old^2*(5/8-3/16*phi_old^2)))*(phi_old>=-1.0)*(phi_old<=1.0)+1*(phi_old>1.0)";

    // 有効ヤング率と形状勾配 (感度)
    private static final String EXPR_E_EFF = "root.E0 * chiP";
    private static final String EXPR_TD1_LOCAL = "((A1_v*(solid.eXX+solid.eYY)^2 + 2*A2_v*(solid.eXX^2 + solid.eYY^2 + 2*solid.eXY^2))) * root.E0 * chiP";

    // 【追加】正規化係数 AbsTd1 の数式 (感度の平均値)
    // intop1(TD1_local) で全領域の感度を積分し、intop1(1.0) で割ることで平均を出しているのだ
    private static final String EXPR_ABS_TD1 = "withsol('sol1', intop1(TD1_local) / intop1(1.0))";

    // メソッド
    public void setupVariables(Model model) {

        var v = model.component("comp1").variable().create("var1");

        v.set("phi_old", "1.0");
        v.set("A2_v", EXPR_A2);
        v.set("A1_v", EXPR_A1);
        v.set("chi", EXPR_CHI);
        v.set("chiP", EXPR_CHI_P);
        v.set("chiV", EXPR_CHI_V);
        v.set("E_eff", EXPR_E_EFF);
        v.set("TD1_local", EXPR_TD1_LOCAL);

        // 【追加】AbsTd1を変数へ定義
        v.set("AbsTd1", EXPR_ABS_TD1);
    }
}