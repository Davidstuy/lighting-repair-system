package com.wenda.lighting.dispatch;

import java.util.ArrayList;
import java.util.List;

public final class AhpUtil {

    private static final double[] RI = {0, 0, 0.58, 0.90, 1.12, 1.24, 1.32, 1.41, 1.45};

    private AhpUtil() {
    }

    public record AhpResult(double[] weights, double lambdaMax, double ci, double cr) {
    }

    public static AhpResult solve(double[][] matrix) {
        int n = matrix.length;
        double[] colSum = new double[n];
        for (int j = 0; j < n; j++) {
            for (int i = 0; i < n; i++) {
                colSum[j] += matrix[i][j];
            }
        }
        double[] weights = new double[n];
        for (int i = 0; i < n; i++) {
            double s = 0;
            for (int j = 0; j < n; j++) {
                s += matrix[i][j] / colSum[j];
            }
            weights[i] = s / n;
        }
        double lambdaSum = 0;
        for (int i = 0; i < n; i++) {
            double ws = 0;
            for (int j = 0; j < n; j++) {
                ws += matrix[i][j] * weights[j];
            }
            lambdaSum += ws / weights[i];
        }
        double lambdaMax = lambdaSum / n;
        double ci = (lambdaMax - n) / (n - 1);
        double ri = RI[n - 1];
        double cr = ri == 0 ? 0 : ci / ri;
        return new AhpResult(weights, lambdaMax, ci, cr);
    }

    public static List<String> describe(AhpResult result) {
        List<String> lines = new ArrayList<>();
        lines.add("lambdaMax=" + String.format("%.4f", result.lambdaMax()));
        lines.add("CI=" + String.format("%.4f", result.ci()));
        lines.add("CR=" + String.format("%.4f", result.cr()));
        lines.add("pass=" + (result.cr() < 0.1));
        return lines;
    }
}
