package org.azurtian.hms.common.exception;

public class UnauthenticatedException extends BizException {
    public UnauthenticatedException(String message) {
        super(401, message);
    }
}
