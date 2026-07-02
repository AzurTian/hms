package org.azurtian.hms.auth.service;

import org.azurtian.hms.framework.security.CurrentUser;

public record LoginResult(String token, CurrentUser user) {
}
