package com.ruraltracker.pago.domain.model;

/** Para qué es el cobro. La fianza y su devolución no cuentan como ingreso de la estancia. */
public enum ConceptoPago {
    SENAL, RESTO, FIANZA, DEVOLUCION, OTRO
}
