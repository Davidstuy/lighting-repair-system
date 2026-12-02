package com.wenda.lighting.dispatch;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class GeoUtilTest {

    @Test
    void samePointIsZeroDistance() {
        assertThat(GeoUtil.haversineKm(117.242, 31.851, 117.242, 31.851))
                .isCloseTo(0.0, within(1e-9));
    }

    @Test
    void distanceIsSymmetric() {
        double ab = GeoUtil.haversineKm(117.242, 31.851, 116.407, 39.904);
        double ba = GeoUtil.haversineKm(116.407, 39.904, 117.242, 31.851);
        assertThat(ab).isCloseTo(ba, within(1e-9));
    }

    @Test
    void beijingToShanghaiIsAbout1067Km() {
        double km = GeoUtil.haversineKm(116.407, 39.904, 121.473, 31.230);
        assertThat(km).isBetween(1050.0, 1090.0);
    }

    @Test
    void oneDegreeLatitudeIsAbout111Km() {
        double km = GeoUtil.haversineKm(117.0, 31.0, 117.0, 32.0);
        assertThat(km).isCloseTo(111.19, within(0.5));
    }
}
