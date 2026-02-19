package org.example.roop;

import com.comsol.model.Model;
import org.example.study.Study;

public class Mainroop {
    private final Model model;
    private final Study studyManager;

    private final int maxIterations = 100;
    private final double gvMax = 0.4;
    private double lagGv = 0.5; // 初期から削る圧力をかけるのだ

    public Mainroop(Model model, Study studyManager) {
        this.model = model;
        this.studyManager = studyManager;
    }

    public void optimize() {
        System.out.println("=== Starting Topology Optimization: Breaking the 1.0 Wall ===");

        try {
            // --- Step A: 定数定義の削除（これが動かない原因なのだ！） ---
            // Variables(var1) にある phi=1.0 という固定定義を削除するのだ
            model.component("comp1").variable("var1").remove("phi");

            // 代わりに PDE の「初期値」機能を使って 1.0 をセットするのだ
            // これで「最初は1.0だが、計算によって変化できる」状態になるのだ
            model.component("comp1").physics("c").feature("init1").set("phi", "1.0");

            // --- Step B: パラメータの強気設定 ---
            model.param().set("AbsTd1", "1.0");
            model.param().set("CdF", "10.0"); // 変化を速めるために大きくしたのだ
            model.param().set("dt", "1.0"); // ステップ幅も大きくするのだ

            for (int iter = 1; iter <= maxIterations; iter++) {
                System.out.println("\n--- Iteration " + iter + " ---");

                // --- 1. 弾性解析の実行 (sol3) ---
                studyManager.runSolid();
                model.sol("sol3").updateSolution();

                // 制御権をユーザーに移譲
                if (iter == 1) {
                    model.sol("sol3").feature("v1").set("control", "user");
                    model.sol("sol4").feature("v1").set("control", "user");
                }

                // --- 2. 初期値の引き継ぎ設定 (Iteration 2以降) ---
                if (iter > 1) {
                    model.sol("sol3").feature("v1").set("initmethod", "sol");
                    model.sol("sol3").feature("v1").set("initsol", "sol4");

                    model.sol("sol4").feature("v1").set("initmethod", "sol");
                    model.sol("sol4").feature("v1").set("initsol", "sol4");
                }

                // --- 3. ソース項の同期 (住所付き comp1.TD1_local) ---
                String sourceFormula = "10.0 * root.CdF * (root.LagGv - withsol('sol3', comp1.TD1_local) / root.AbsTd1)";
                model.component("comp1").physics("c").feature("cfeq1").set("f", sourceFormula);

                // --- 4. 形状更新 (PDE: sol4) の実行 ---
                studyManager.runLevelset();
                model.sol("sol4").updateSolution();

                // --- 5. phi の平均値（体積率）を表示 ---
                double phiAvg = getAverageValue("phi", "dset4");
                System.out
                        .println(String.format("[Verification] Iter: %d | Volume Rate (phi_avg): %.4f", iter, phiAvg));

                // --- 6. ラグランジュ未定乗数の更新 ---
                updateLagrangeMultiplier();
                System.out.println("Current LagGv: " + String.format("%.4f", lagGv));

                // --- 7. 保存 ---
                if (iter % 20 == 0) {
                    model.save("Topology_Result_Step_" + iter + ".mph");
                }
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void updateLagrangeMultiplier() {
        double currentVol = getAverageValue("chiV", "dset4");
        double diff = currentVol - gvMax;
        lagGv += 0.1 * diff;
        model.param().set("LagGv", String.valueOf(lagGv));
    }

    private double getAverageValue(String expr, String dset) {
        if (model.result().numerical().index("temp_eval") >= 0) {
            model.result().numerical().remove("temp_eval");
        }
        var eval = model.result().numerical().create("temp_eval", "EvalGlobal");
        eval.set("expr", "intop1(" + expr + ")/intop1(1)");
        eval.set("data", dset);
        double[][] results = eval.getReal();
        model.result().numerical().remove("temp_eval");
        return (results != null && results.length > 0) ? results[0][0] : 0.0;
    }
}