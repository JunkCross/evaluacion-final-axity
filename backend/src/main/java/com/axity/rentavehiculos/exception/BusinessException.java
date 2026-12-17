package com.axity.rentavehiculos.exception;

/**
 * Se lanza cuando no se cumple alguna regla de negocio
 * (ej. vehiculo no disponible, fechas invalidas, etc.)
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
