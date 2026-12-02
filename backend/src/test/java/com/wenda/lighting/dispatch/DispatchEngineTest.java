package com.wenda.lighting.dispatch;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class DispatchEngineTest {

    private final DispatchEngine engine = new DispatchEngine(0.25, 0.30, 0.25, 0.20);

    @Test
    void emptyCandidatesReturnEmpty() {
        assertThat(engine.rank(List.of(), 3)).isEmpty();
    }

    @Test
    void dominantCandidateRanksFirstAndWorstLast() {
        var a = new DispatchEngine.Candidate(1, 1, 1, 5, 5);
        var b = new DispatchEngine.Candidate(2, 5, 10, 3, 30);
        var c = new DispatchEngine.Candidate(3, 3, 5, 4, 15);
        List<DispatchEngine.Scored> ranked = engine.rank(List.of(b, c, a), 3);
        assertThat(ranked).extracting(DispatchEngine.Scored::workerId).containsExactly(1L, 3L, 2L);
        assertThat(ranked.get(0).score()).isCloseTo(1.0, within(1e-9));
        assertThat(ranked.get(2).score()).isCloseTo(0.0, within(1e-9));
    }

    @Test
    void topNTruncatesResult() {
        var a = new DispatchEngine.Candidate(1, 1, 1, 5, 5);
        var b = new DispatchEngine.Candidate(2, 5, 10, 3, 30);
        var c = new DispatchEngine.Candidate(3, 3, 5, 4, 15);
        assertThat(engine.rank(List.of(a, b, c), 2)).hasSize(2);
        assertThat(engine.rank(List.of(a, b, c), 99)).hasSize(3);
    }

    @Test
    void allEqualCandidatesNormalizeToOne() {
        var a = new DispatchEngine.Candidate(1, 3, 5, 4, 15);
        var b = new DispatchEngine.Candidate(2, 3, 5, 4, 15);
        List<DispatchEngine.Scored> ranked = engine.rank(List.of(a, b), 3);
        for (DispatchEngine.Scored s : ranked) {
            assertThat(s.loadNorm()).isCloseTo(1.0, within(1e-9));
            assertThat(s.distanceNorm()).isCloseTo(1.0, within(1e-9));
            assertThat(s.ratingNorm()).isCloseTo(1.0, within(1e-9));
            assertThat(s.responseNorm()).isCloseTo(1.0, within(1e-9));
            assertThat(s.score()).isCloseTo(1.0, within(1e-9));
        }
    }

    @Test
    void weightsAreRenormalizedWhenNotSummingToOne() {
        DispatchEngine e = new DispatchEngine(1, 1, 1, 1);
        var a = new DispatchEngine.Candidate(1, 1, 1, 5, 5);
        var b = new DispatchEngine.Candidate(2, 5, 10, 3, 30);
        List<DispatchEngine.Scored> ranked = e.rank(List.of(a, b), 2);
        assertThat(ranked.get(0).score()).isCloseTo(1.0, within(1e-9));
        assertThat(ranked.get(1).score()).isCloseTo(0.0, within(1e-9));
    }

    @Test
    void distanceWeightDominatesWhenLoadAndRatingTie() {
        DispatchEngine e = new DispatchEngine(0.25, 0.30, 0.25, 0.20);
        var near = new DispatchEngine.Candidate(1, 3, 2, 4, 15);
        var far = new DispatchEngine.Candidate(2, 3, 20, 4, 15);
        List<DispatchEngine.Scored> ranked = e.rank(List.of(far, near), 2);
        assertThat(ranked.get(0).workerId()).isEqualTo(1L);
    }
}
