package com.rideease.model;

import java.math.BigDecimal;

public record ExtraService(int id, String name, BigDecimal price) {
    public ExtraService {
        ModelChecks.requireId(id);
        name = ModelChecks.text(name, "Extra service");
        price = ModelChecks.money(price);
    }
}
