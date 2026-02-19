package org.example.physics;

import com.comsol.model.Model;

public class Physics {

    // フィールド
    private static final String PHYSICS_TAG = "solid";

    // 左端の3つの長方形の辺（1, 3, 5番）を指定して固定
    private static final int[] FIXED_BOUNDARY_IDS = { 1, 3, 5 };

    // 荷重をかける境界番号（中央右端の 9番）
    private static final int LOAD_BOUNDARY_ID = 9;

    // 荷重の強さ（下向きなのでマイナス）
    private static final String LOAD_VALUE_Y = "-1e6";

    public void setupPhysics(Model model) {
        // 1. 物理インターフェースの作成
        // "solid" というタグを付けることで、トポロジー最適化の数式と連携
        var solid = model.component("comp1").physics().create(PHYSICS_TAG, "SolidMechanics", "geom1");

        // 2. 固定端の設定
        // 配列 FIXED_BOUNDARY_IDS を渡すことで、1, 3, 5 番をまとめて固定
        solid.create("fix1", "Fixed", 1).selection().set(FIXED_BOUNDARY_IDS);

        // 3. 境界荷重の設定
        // 特定の境界（9番）に力を加える
        var load1 = solid.create("load1", "BoundaryLoad", 1);
        load1.selection().set(LOAD_BOUNDARY_ID);

        // 4. 荷重ベクトルの設定 (X, Y, Z の順)
        // Y方向に LOAD_VALUE_Y を指定することで、垂直下向きの力を再現
        load1.set("forceReferenceArea", new String[] { "0", LOAD_VALUE_Y, "0" });
    }
}