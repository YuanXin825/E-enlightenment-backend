package com.zlw.eenlightenmentbackend.modules.auth.config;

import com.zlw.eenlightenmentbackend.modules.auth.model.entity.ParentAccount;
import com.zlw.eenlightenmentbackend.modules.auth.repository.ParentAccountRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;

@Configuration
public class ParentAccountBootstrap {
    @Bean
    ApplicationRunner bootstrapParentAccount(
            ParentAccountRepository accounts,
            PasswordEncoder passwordEncoder,
            @Value("${app.parent.email:}") String email,
            @Value("${app.parent.password:}") String password,
            @Value("${app.parent.display-name:家长}") String displayName) {
        return args -> {
            if (!StringUtils.hasText(email) || !StringUtils.hasText(password)) {
                return;
            }
            if (!accounts.existsByEmailIgnoreCase(email)) {
                accounts.save(new ParentAccount(email.trim(), passwordEncoder.encode(password), displayName));
            }
        };
    }
}
