package com.codewithdondamzy.librarymanagementsystem.Config;


import com.codewithdondamzy.librarymanagementsystem.models.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;


public class UserPrincipal implements UserDetails {

    private final User user;
    public UserPrincipal(User user) {
        this.user = user;
    }

    public String getEmailAddress() {
        return user.getEmailAddress();
    }
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
//        String role =  this.user.getUserMembershipType().name();
        return Collections.singleton(new SimpleGrantedAuthority(user.getUserMembershipType().name()));
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getUserName();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return UserDetails.super.isEnabled();
    }

    public String getPhoneNumber() {
        return user.getPhoneNumber();
    }
}
