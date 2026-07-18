package com.haleluque.stocktrading.entity;

import java.math.BigDecimal;

public class TaxConfig {

    private BigDecimal rate;
    private BigDecimal exemptionThreshold;

    public TaxConfig() {
    }

    public TaxConfig(BigDecimal rate, BigDecimal exemptionThreshold) {
        this.rate = rate;
        this.exemptionThreshold = exemptionThreshold;
    }

    public BigDecimal getRate() {
        return rate;
    }

    public void setRate(BigDecimal rate) {
        this.rate = rate;
    }

    public BigDecimal getExemptionThreshold() {
        return exemptionThreshold;
    }

    public void setExemptionThreshold(BigDecimal exemptionThreshold) {
        this.exemptionThreshold = exemptionThreshold;
    }
}
