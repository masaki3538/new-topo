package org.example.study;

import com.comsol.model.Model;

/**
 * 構造解析(std1)とレベルセット更新(std2)のスタディ設定を管理するクラスなのだ。
 */
public class Study {

    private final Model model;

    // --- フィールド（タグ名の定数化） ---
    private static final String STD_SOLID = "std1";
    private static final String SOL_SOLID = "sol1";
    private static final String STD_LS = "std2";
    private static final String SOL_LS = "sol2";

    public Study(Model model) {
        this.model = model;
    }

    /**
     * スタディとソルバー構成をセットアップするのだ。
     */
    public void setup() {
        createSolidStudy();
        createLevelsetStudy();
    }

    private void createSolidStudy() {
        // スタディ(std1)のチェック
        if (model.study().index(STD_SOLID) < 0) {
            var std = model.study().create(STD_SOLID);
            std.create("stat", "Stationary").set("activate", new String[] { "solid", "on", "c", "off" });
        }

        // --- sol1 を構成し、sol3 を完全に排除するのだ ---
        if (model.sol().index(SOL_SOLID) < 0) {
            model.sol().create(SOL_SOLID).study(STD_SOLID);

            // 自動生成を実行して sol1 内に従属変数(u)などを作らせるのだ
            model.sol(SOL_SOLID).createAutoSequence(STD_SOLID);

            // java.java で sol3 に対して行っていたラベル付けなどを sol1 に対して行うのだ
            model.sol(SOL_SOLID).feature("st1").label("方程式をコンパイル: 定常");
            model.sol(SOL_SOLID).feature("v1").label("従属変数 1");
            model.sol(SOL_SOLID).feature("s1").label("定常ソルバー 1");
        }
    }

    private void createLevelsetStudy() {
        if (model.study().index(STD_LS) < 0) {
            var std = model.study().create(STD_LS);
            var stat = std.create("stat", "Stationary");
            stat.set("activate", new String[] { "solid", "off", "c", "on" });

            // 初期値の設定は、前の結果をシードにするために残しておいてOKなのだ
            stat.set("initmethod", "sol");
            stat.set("initsol", SOL_SOLID);
        }

        if (model.sol().index(SOL_LS) < 0) {
            model.sol().create(SOL_LS).study(STD_LS);
            // レベルセット側も自動生成を呼ぶだけで十分なのだ
            model.sol(SOL_LS).createAutoSequence(STD_LS);

            // 【重要】ここに書いていた valuesfrom や notsolved の処理は
            // すべて削除していいのだ。
        }
    }

    /**
     * 構造解析を実行するのだ。
     */
    public void runSolid() {
        // 実行前に sol1 と std1 の紐付けを念押しし、runNoGen で実行するのだ
        model.sol(SOL_SOLID).study(STD_SOLID);
        model.study(STD_SOLID).runNoGen();
    }

    /**
     * レベルセット更新を実行するのだ。
     */
    public void runLevelset() {
        model.sol(SOL_LS).study(STD_LS);
        model.study(STD_LS).runNoGen();
    }
}