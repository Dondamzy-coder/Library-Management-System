package com.codewithdondamzy.librarymanagementsystem.service;


import com.codewithdondamzy.librarymanagementsystem.models.User;
import com.codewithdondamzy.librarymanagementsystem.Config.UserPrincipal;
import com.codewithdondamzy.librarymanagementsystem.repository.UserRepository;
import lombok.Getter;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class MyUserDetailsService implements org.springframework.security.core.userdetails.UserDetailsService {
    private final UserRepository userRepository;

    public MyUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String userName) throws UsernameNotFoundException {
        User user = userRepository.findUserByUserName(userName)
                .orElseThrow(() -> new UsernameNotFoundException("User with userName " + userName + " not found"));
        return new UserPrincipal(user);
    }

}
