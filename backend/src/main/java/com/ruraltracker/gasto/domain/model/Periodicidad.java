package com.ruraltracker.gasto.domain.model;

public enum Periodicidad {
    MENSUAL(1), TRIMESTRAL(3), SEMESTRAL(6), ANUAL(12);

    private final int meses;

    Periodicidad(int meses) {
        this.meses = meses;
    }

    public int meses() {
        return meses;
    }
}
