package org.example;

import com.comsol.model.*;
import com.comsol.model.util.*;
import org.example.material.Isotropic;
import org.example.model.Geometry;

public class Check_mesh {
    public static void main(String[] args) {
        try {
            // COMSOLサーバーに接続
            ModelUtil.connect("localhost", 2036);
            Model model = ModelUtil.create("TopologyOptimization");

            // ジオメトリ作成
            Geometry geo = new Geometry();
            geo.setupGeometry(model);

            // 材料パラメータ追加
            Isotropic iso = new Isotropic(1.0, 0.3);
            iso.setupparameters(model);

            // メッシュ作成
            model.component("comp1").mesh().create("mesh1");
            model.component("comp1").mesh("mesh1").run();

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
