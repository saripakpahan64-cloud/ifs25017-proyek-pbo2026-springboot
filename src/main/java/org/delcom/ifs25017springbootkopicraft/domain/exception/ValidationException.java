package org.delcom.ifs25017springbootkopicraft.domain.exception;

/** Input atau data tidak memenuhi aturan validasi. */
public class ValidationException extends DomainException {
    public ValidationException(String message) {
        super(message);
    }
}
