package org.example;

import com.comsol.model.*;
import com.comsol.model.util.*;

import org.example.levelset.Levelsetparam;
import org.example.material.Isotropic;
import org.example.model.Geometry;
import org.example.physics.Physics;
import org.example.variable.Variableparam;

public class Check_physics {
    public static void main(String[] args) {
        try {
            // COMSOLサーバーに接続
            ModelUtil.connect("localhost", 2036);
            Model model = ModelUtil.create("TopologyOptimization");
            model.component().create("comp1", true);

            // ジオメトリ作成(コンポーネント1>ジオメトリ1)
            Geometry geo = new Geometry();
            geo.setupGeometry(model);

            // 材料パラメータ追加(グローバル定義>パラメータ1)
            Isotropic iso = new Isotropic(1.0, 0.3);
            iso.setupparameters(model);

            // レベルセットパラメータ追加(グローバル定義>パラメータ1)
            Levelsetparam lev = new Levelsetparam(0.001, 0.5, 1.0E-4);
            lev.setupparameters(model);

            // メッシュ作成(コンポーネント1>メッシュ1)
            model.component("comp1").mesh().create("mesh1");
            model.component("comp1").mesh("mesh1").run();

            // 積分演算子(コンポーネント1>定義>積分1)
            model.component("comp1").cpl().create("intop1", "Integration").selection().all();

            // 境界条件の設定(コンポーネント1>物理場1)
            Physics phy = new Physics();
            phy.setupPhysics(model);

            // 変数パラメータ追加
            Variableparam var = new Variableparam();
            var.setupVariables(model);

            // 保存と終了
            model.save("TopologyResult.mph");
            System.out.println("\nModel created and saved successfully!");

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            // 接続終了
            ModelUtil.disconnect();
        }
    }
}
