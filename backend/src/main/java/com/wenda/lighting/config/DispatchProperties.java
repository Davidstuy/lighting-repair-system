package com.wenda.lighting.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "app.dispatch")
public class DispatchProperties {

    private Weights weights = new Weights();
    private int topN = 3;
    private int maxLoad = 5;

    @Data
    public static class Weights {
        private double load = 0.25;
        private double distance = 0.30;
        private double rating = 0.25;
        private double response = 0.20;
    }
}
