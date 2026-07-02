package org.azurtian.hms.common.exception;

public class ForbiddenException extends BizException {
    public ForbiddenException(String message) {
        super(403, message);
    }
}
