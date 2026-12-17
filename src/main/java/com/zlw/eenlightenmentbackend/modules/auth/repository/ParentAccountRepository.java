package com.zlw.eenlightenmentbackend.modules.auth.repository;

import com.zlw.eenlightenmentbackend.modules.auth.model.entity.ParentAccount;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParentAccountRepository extends JpaRepository<ParentAccount, UUID> {
    Optional<ParentAccount> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
}
