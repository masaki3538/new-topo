package org.example.study;

import com.comsol.model.Model;

/**
 * 構造解析(std1)とレベルセット更新(std2)のスタディ設定を管理するクラスなのだ。
 */
public class Study {

    private final Model model;

    private static final String STD_SOLID = "std1";
    private static final String SOL_SOLID = "sol1";
    private static final String STD_LS = "std2";
    private static final String SOL_LS = "sol2";

    public Study(Model model) {
        this.model = model;
    }

    public void setup() {
        createSolidStudy();
        createLevelsetStudy();
    }

    // Study.java の createSolidStudy メソッド内
    private void createSolidStudy() {
        if (model.study().index(STD_SOLID) < 0) {
            model.study().create(STD_SOLID).create("stat", "Stationary")
                    .set("activate", new String[] { "solid", "on", "c", "off" });
        }

        if (model.sol().index(SOL_SOLID) < 0) {
            model.sol().create(SOL_SOLID).study(STD_SOLID);
            // ★自動生成を呼ぶことで dset1 というデータセットが作られるのだ
            model.sol(SOL_SOLID).createAutoSequence(STD_SOLID);
        }
    }

    private void createLevelsetStudy() {
        if (model.study().index(STD_LS) < 0) {
            var std = model.study().create(STD_LS);
            var stat = std.create("stat", "Stationary");
            stat.set("activate", new String[] { "solid", "off", "c", "on" });

            // 初期値の設定：構造解析の結果 (SOL_SOLID) をシードにするのだ
            stat.set("initmethod", "sol");
            stat.set("initsol", SOL_SOLID);
        }

        if (model.sol().index(SOL_LS) < 0) {
            model.sol().create(SOL_LS).study(STD_LS);
            // レベルセット側も自動生成を呼び出すのだ
            model.sol(SOL_LS).createAutoSequence(STD_LS);

            model.sol(SOL_LS).feature("st1").label("方程式をコンパイル: レベルセット");
            model.sol(SOL_LS).feature("v1").label("従属変数: レベルセット");
            model.sol(SOL_LS).feature("s1").label("定常ソルバー: レベルセット");
        }
    }

    public void runSolid() {
        // 実行前に紐付けを確認するのだ
        model.sol(SOL_SOLID).study(STD_SOLID);
        model.study(STD_SOLID).runNoGen();
    }

    public void runLevelset() {
        model.sol(SOL_LS).study(STD_LS);
        model.study(STD_LS).runNoGen();
    }
}