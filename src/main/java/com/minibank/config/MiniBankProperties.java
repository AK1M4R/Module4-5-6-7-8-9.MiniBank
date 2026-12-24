package com.minibank.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component
@ConfigurationProperties(prefix = "minibank")
public class MiniBankProperties {
    
    // Имя поля должно строго совпадать с ключом в yml (large-transfer-threshold)
    private BigDecimal largeTransferThreshold;

    public BigDecimal getLargeTransferThreshold() {
        return largeTransferThreshold;
    }

    public void setLargeTransferThreshold(BigDecimal largeTransferThreshold) {
        this.largeTransferThreshold = largeTransferThreshold;
    }
}