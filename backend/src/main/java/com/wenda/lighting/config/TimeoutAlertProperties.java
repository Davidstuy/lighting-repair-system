package com.wenda.lighting.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "app.timeout-alert")
public class TimeoutAlertProperties {

    private int scanIntervalMinutes = 10;
    private int pendingAssignHours = 2;
    private int assignedNoResponseHours = 1;
    private int checkinGraceMinutes = 30;
    private int quoteConfirmHours = 24;
}
