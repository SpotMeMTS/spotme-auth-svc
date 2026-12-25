package com.mts.spotmerest.mappers;

import com.spotme.spring.user.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserDAO
        extends JpaRepository<UserAccount, UUID> {

        Optional<UserAccount> findByUsername(String username);

        Optional<UserAccount> findByEmail(String email);

        boolean existsByEmail(String email);

        boolean existsByUsername(String username);

        @NonNull Optional<UserAccount> findById(@NonNull UUID id);
}

