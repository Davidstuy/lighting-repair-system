package com.wenda.lighting.dispatch;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class DispatchEngine {

    public record Candidate(long workerId, double load, double distanceKm, double rating, double responseMinutes) {
    }

    public record Scored(long workerId, double score, double loadNorm, double distanceNorm, double ratingNorm, double responseNorm) {
    }

    private final double wLoad;
    private final double wDistance;
    private final double wRating;
    private final double wResponse;

    public DispatchEngine(double wLoad, double wDistance, double wRating, double wResponse) {
        double sum = wLoad + wDistance + wRating + wResponse;
        this.wLoad = wLoad / sum;
        this.wDistance = wDistance / sum;
        this.wRating = wRating / sum;
        this.wResponse = wResponse / sum;
    }

    public List<Scored> rank(List<Candidate> candidates, int topN) {
        if (candidates.isEmpty()) {
            return List.of();
        }
        double minLoad = candidates.stream().mapToDouble(Candidate::load).min().orElse(0);
        double maxLoad = candidates.stream().mapToDouble(Candidate::load).max().orElse(0);
        double minDist = candidates.stream().mapToDouble(Candidate::distanceKm).min().orElse(0);
        double maxDist = candidates.stream().mapToDouble(Candidate::distanceKm).max().orElse(0);
        double minRating = candidates.stream().mapToDouble(Candidate::rating).min().orElse(0);
        double maxRating = candidates.stream().mapToDouble(Candidate::rating).max().orElse(0);
        double minResp = candidates.stream().mapToDouble(Candidate::responseMinutes).min().orElse(0);
        double maxResp = candidates.stream().mapToDouble(Candidate::responseMinutes).max().orElse(0);

        List<Scored> scored = new ArrayList<>();
        for (Candidate c : candidates) {
            double loadNorm = normLowerBetter(c.load(), minLoad, maxLoad);
            double distanceNorm = normLowerBetter(c.distanceKm(), minDist, maxDist);
            double ratingNorm = normHigherBetter(c.rating(), minRating, maxRating);
            double responseNorm = normLowerBetter(c.responseMinutes(), minResp, maxResp);
            double score = wLoad * loadNorm + wDistance * distanceNorm + wRating * ratingNorm + wResponse * responseNorm;
            scored.add(new Scored(c.workerId(), score, loadNorm, distanceNorm, ratingNorm, responseNorm));
        }
        scored.sort(Comparator.comparingDouble(Scored::score).reversed());
        return scored.subList(0, Math.min(topN, scored.size()));
    }

    private static double normLowerBetter(double v, double min, double max) {
        if (max == min) {
            return 1.0;
        }
        return (max - v) / (max - min);
    }

    private static double normHigherBetter(double v, double min, double max) {
        if (max == min) {
            return 1.0;
        }
        return (v - min) / (max - min);
    }
}
