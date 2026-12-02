package com.wenda.lighting.dispatch;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class AhpUtilTest {

    @Test
    void equalJudgementGivesUniformWeightsAndZeroCr() {
        double[][] m = {
                {1, 1, 1, 1},
                {1, 1, 1, 1},
                {1, 1, 1, 1},
                {1, 1, 1, 1}};
        AhpUtil.AhpResult r = AhpUtil.solve(m);
        assertThat(r.weights()).hasSize(4);
        for (double w : r.weights()) {
            assertThat(w).isCloseTo(0.25, within(1e-9));
        }
        assertThat(r.lambdaMax()).isCloseTo(4.0, within(1e-9));
        assertThat(r.ci()).isCloseTo(0.0, within(1e-9));
        assertThat(r.cr()).isCloseTo(0.0, within(1e-9));
    }

    @Test
    void perfectlyConsistentMatrixRecoversWeightsAndPassesCr() {
        double[] w = {0.4, 0.3, 0.2, 0.1};
        double[][] m = new double[4][4];
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                m[i][j] = w[i] / w[j];
            }
        }
        AhpUtil.AhpResult r = AhpUtil.solve(m);
        double sum = 0;
        for (int i = 0; i < 4; i++) {
            assertThat(r.weights()[i]).isCloseTo(w[i], within(1e-6));
            sum += r.weights()[i];
        }
        assertThat(sum).isCloseTo(1.0, within(1e-9));
        assertThat(r.cr()).isLessThan(0.1);
        assertThat(r.lambdaMax()).isCloseTo(4.0, within(1e-6));
    }

    @Test
    void weightsAlwaysSumToOne() {
        double[][] m = {
                {1, 3, 5, 7},
                {1.0 / 3, 1, 3, 5},
                {1.0 / 5, 1.0 / 3, 1, 3},
                {1.0 / 7, 1.0 / 5, 1.0 / 3, 1}};
        AhpUtil.AhpResult r = AhpUtil.solve(m);
        double sum = 0;
        for (double v : r.weights()) {
            assertThat(v).isPositive();
            sum += v;
        }
        assertThat(sum).isCloseTo(1.0, within(1e-9));
        assertThat(r.lambdaMax()).isGreaterThanOrEqualTo(4.0 - 1e-9);
        assertThat(r.cr()).isGreaterThanOrEqualTo(0.0);
    }

    @Test
    void describeReportsPassFlag() {
        double[][] m = {{1, 1}, {1, 1}};
        AhpUtil.AhpResult r = AhpUtil.solve(m);
        assertThat(AhpUtil.describe(r)).anyMatch(line -> line.equals("pass=true"));
    }
}
