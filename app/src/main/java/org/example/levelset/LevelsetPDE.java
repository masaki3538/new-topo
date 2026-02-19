package org.example.levelset;

import com.comsol.model.Model;
import com.comsol.model.physics.Physics; // もし波線が出るならここをフルネームに書き換えるのだ

/**
 * レベルセット法による形状更新用PDEを管理するクラスなのだ。
 */
public class LevelsetPDE {

    // フィールド
    private final Model model;

    private static final String PHYSICS_TAG = "c";
    private static final String FIELD_NAME = "phi";
    private static final int[] PRESERVED_BOUNDARIES = { 1, 3, 5, 9 };

    private static final String SOURCE_TERM = "(phi_old/root.dt) + 10.0 * root.CdF * (root.LagGv - withsol('sol1',comp1.TD1_local)/AbsTd1)";
    private static final String DIFFUSION_COEFF = "root.tau * root.L_param^2";
    private static final String ABSORPTION_TERM = "1/root.dt";

    // コンストラクタ
    public LevelsetPDE(Model model) {
        this.model = model;
    }

    // メソッド
    public void setup() {
        Physics pde = createPhysicsInterface();
        configureEquation(pde);
        setBoundaryConditions(pde);
    }

    private Physics createPhysicsInterface() {
        // フィールドの model を使うのだ
        var pde = model.component("comp1").physics().create(PHYSICS_TAG, "CoefficientFormPDE", "geom1");
        pde.field("dimensionless").field(FIELD_NAME);
        return pde;
    }

    private void configureEquation(Physics pde) {
        var cfe = pde.feature("cfeq1");
        cfe.set("f", SOURCE_TERM);
        cfe.set("c", new String[] { DIFFUSION_COEFF, "0", "0", DIFFUSION_COEFF });
        cfe.set("a", ABSORPTION_TERM);
        cfe.set("da", "0");
    }

    private void setBoundaryConditions(Physics pde) {
        var dir = pde.create("dir1", "DirichletBoundary", 1);
        dir.selection().set(PRESERVED_BOUNDARIES);
        dir.set("r", "1.0");
    }
}