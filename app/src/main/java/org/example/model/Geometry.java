package org.example.model;

import com.comsol.model.Model;


public class Geometry {

        // --- フィールド (設定値の管理) ---
        // 幅は共通
        private static final String WIDTH = "1.0";

        // 各領域の高さ
        private static final String HEIGHT_LOWER = "0.44";
        private static final String HEIGHT_MIDDLE = "0.12";
        private static final String HEIGHT_UPPER = "0.44";

        // 各領域の開始位置 (Y座標)
        private static final String POS_Y_LOWER = "0.0";
        private static final String POS_Y_MIDDLE = "0.44"; // LOWERの高さの直後
        private static final String POS_Y_UPPER = "0.56"; // MIDDLEの高さの直後

        /**
         * ジオメトリ（3層の長方形）を構築するメソッドなのだ
         */
        public void setupGeometry(Model model) {
                // 2次元(2)のジオメトリコンポーネントを作成
                var geom = model.component("comp1").geom().create("geom1", 2);

                // 1. 下側長方形 (r1)
                geom.create("r1", "Rectangle")
                                .set("size", new String[] { WIDTH, HEIGHT_LOWER })
                                .set("pos", new String[] { "0.0", POS_Y_LOWER });

                // 2. 中央長方形 (r2) - ここが荷重を受ける層になるのだ
                geom.create("r2", "Rectangle")
                                .set("size", new String[] { WIDTH, HEIGHT_MIDDLE })
                                .set("pos", new String[] { "0.0", POS_Y_MIDDLE });

                // 3. 上側長方形 (r3)
                geom.create("r3", "Rectangle")
                                .set("size", new String[] { WIDTH, HEIGHT_UPPER })
                                .set("pos", new String[] { "0.0", POS_Y_UPPER });

                // 4. 合体 (Union)
                // input セレクションに作成した3つのオブジェクトを指定するのだ
                geom.create("union1", "Union").selection("input").set("r1", "r2", "r3");

                // ジオメトリの構築実行
                geom.run();
        }
}