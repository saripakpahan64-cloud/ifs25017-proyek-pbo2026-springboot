package org.delcom.ifs25017springbootkopicraft.domain.exception;

/** Basis semua kesalahan aturan bisnis pada domain KopiCraft. */
public class DomainException extends RuntimeException {
    public DomainException(String message) {
        super(message);
    }

    public DomainException(String message, Throwable cause) {
        super(message, cause);
    }
}
