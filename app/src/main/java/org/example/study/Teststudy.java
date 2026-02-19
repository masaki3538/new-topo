package org.example.study;

import com.comsol.model.Model;

public class Teststudy {
    private final Model model;

    // --- tag.java に基づく正しいタグ名の定数化 ---
    private static final String STD_SOLID = "std1";
    private static final String SOL_SOLID = "sol3"; // withsol が参照しているターゲットなのだ
    private static final String STD_LS = "std2";
    private static final String SOL_LS = "sol4"; // レベルセットの実行実体なのだ

    public Teststudy(Model model) {
        this.model = model;
    }

    public void runSolid() {
        // std1 を実行することで、紐付けられた sol3 (dset3) が更新されるのだ
        model.study(STD_SOLID).runNoGen();
    }

    public void runLevelset() {
        // std2 を実行することで、紐付けられた sol4 (dset4) が更新されるのだ
        model.study(STD_LS).runNoGen();
    }
}
