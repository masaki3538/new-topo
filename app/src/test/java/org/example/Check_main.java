package org.example;

import com.comsol.client.interfaces.s;
import com.comsol.model.*;
import com.comsol.model.util.*;

import org.example.levelset.LevelsetPDE;
import org.example.levelset.Levelsetparam;
import org.example.material.Isotropic;
import org.example.model.Geometry;
import org.example.physics.Physics;
import org.example.variable.Variableparam;
import org.example.levelset.Pdeparam;
import org.example.study.Study;
import org.example.roop.Mainroop;

public class Check_main {
    public static void main(String[] args) {
        try {
            // COMSOLサーバーに接続
            ModelUtil.connect("localhost", 2036);

            // メモリ上のモデルタグ一覧（tags）を取得してチェックするのだ
            String[] tags = ModelUtil.tags();
            boolean exists = false;
            for (String s : tags) {
                if (s.equals("TopologyOptimization")) {
                    exists = true;
                    break;
                }
            }

            // もしメモリ上に同じ名前のモデルがあれば、完全に消去して「本当の0」にするのだ
            if (exists) {
                ModelUtil.remove("TopologyOptimization");
            }

            Model model = ModelUtil.create("TopologyOptimization");
            model.component().create("comp1", true);

            // ジオメトリ作成(コンポーネント1>ジオメトリ1)
            Geometry geo = new Geometry();
            geo.setupGeometry(model);

            // 積分演算子(コンポーネント1>定義>積分1)
            model.component("comp1").cpl().create("intop1", "Integration").selection().all();

            // 境界条件の設定(コンポーネント1>固体力学)
            Physics phy = new Physics();
            phy.setupPhysics(model);

            // レベルセットPDEの設定(コンポーネント1>定義>PDE1)
            LevelsetPDE levPDE = new LevelsetPDE(model);
            levPDE.createInterface();

            // レベルセットパラメータ追加(グローバル定義>パラメータ1)
            Levelsetparam lev = new Levelsetparam(0.001, 0.5, 1.0E-4);
            lev.setupparameters(model);

            // レベルセットPDFパラメータ追加
            Pdeparam pde = new Pdeparam(1.0, 0.5, 700);
            pde.setupparameters(model);

            // 材料パラメータ追加(グローバル定義>パラメータ1)
            Isotropic iso = new Isotropic(1e11, 0.3);
            iso.setupparameters(model);

            // スタディの設定(スタディ1,スタディ2)
            Study study = new Study(model);
            study.setup();

            // 変数パラメータ追加(コンポーネント1>定義>変数1)
            Variableparam var = new Variableparam();
            var.setupVariables(model);

            levPDE.setupEquation(); // SOURCE_TERM (sol1参照) が成功！

            // メッシュ作成(コンポーネント1>メッシュ1)
            model.component("comp1").mesh().create("mesh1");
            model.component("comp1").mesh("mesh1").run();

            // --- 実行と検証フェーズ ---
            System.out.println("Starting Topology Optimization...");
            System.out.println("--- Single Step Verification Start ---");

            // 1. 構造解析を実行（sol3 / dset3 が更新されるのだ）
            study.runSolid();

            // ★ここで AbsTd1 を「数式」に書き換える（sol1 にデータがあるのでエラーにならない！）
            model.component("comp1").variable("var1")
                    .set("AbsTd1", "withsol('sol1', intop1(TD1_local) / intop1(1.0))");

            var evalStrain = model.result().numerical().create("eval_strain", "Interp");
            evalStrain.set("data", "dset1"); // tag.java の構成に合わせているのだ
            evalStrain.set("expr", "solid.eXX");
            evalStrain.set("coord", new double[][] { { 0.5 }, { 0.22 } });

            // getData() は 2次元配列 [点][成分] を返すので、[0][0] を指定するのだ
            double[][][] strainData = evalStrain.getData();
            if (strainData != null && strainData.length > 0) {
                // ここで [0][0] を指定することで数値が出るのだ！
                System.out.printf("Step 1 - solid.eXX (sol1) at (0.5, 0.22): %.10e\n", strainData[0][0][0]);
            }
            model.result().numerical().remove("eval_strain");

            // 2. レベルセット更新を実行（sol4 / dset4 が更新されるのだ）
            study.runLevelset();

            var evalPhi = model.result().numerical().create("eval_phi", "Interp");
            evalPhi.set("data", "dset2"); // tag.java の構成に合わせているのだ
            evalPhi.set("expr", "phi");
            evalPhi.set("coord", new double[][] { { 0.5 }, { 0.22 } });

            double[][][] phiData = evalPhi.getData();
            if (phiData != null && phiData.length > 0) {
                // 同じく [0][0] を指定するのだ
                System.out.printf("Step 1 - phi (sol2) at (0.5, 0.22): %.10f\n", phiData[0][0][0]);
            }
            model.result().numerical().remove("eval_phi");

            System.out.println("--- Verification End ---");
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
