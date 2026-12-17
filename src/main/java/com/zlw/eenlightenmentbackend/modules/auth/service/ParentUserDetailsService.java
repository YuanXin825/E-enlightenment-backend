package com.zlw.eenlightenmentbackend.modules.auth.service;

import com.zlw.eenlightenmentbackend.modules.auth.repository.ParentAccountRepository;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class ParentUserDetailsService implements UserDetailsService {
    private final ParentAccountRepository accounts;

    public ParentUserDetailsService(ParentAccountRepository accounts) {
        this.accounts = accounts;
    }

    @Override
    public UserDetails loadUserByUsername(String email) {
        return accounts.findByEmailIgnoreCase(email.trim())
                .orElseThrow(() -> new UsernameNotFoundException("Parent account not found"));
    }
}
