package com.minibank.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@ConfigurationProperties(prefix = "minibank")
public class MiniBankProperties {
    
    private BigDecimal largeTransferThreshold;

    public BigDecimal getLargeTransferThreshold() {
        return largeTransferThreshold;
    }

    public void setLargeTransferThreshold(BigDecimal largeTransferThreshold) {
        this.largeTransferThreshold = largeTransferThreshold;
    }
}
