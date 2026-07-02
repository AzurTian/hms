package org.azurtian.hms.framework.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;

public class HmsUserDetails implements UserDetails {
    private final CurrentUser currentUser;
    private final String password;
    private final boolean enabled;

    public HmsUserDetails(CurrentUser currentUser, String password, boolean enabled) {
        this.currentUser = currentUser;
        this.password = password;
        this.enabled = enabled;
    }

    public CurrentUser currentUser() {
        return currentUser;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return currentUser.permissions().stream().map(SimpleGrantedAuthority::new).toList();
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return currentUser.username();
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }
}
