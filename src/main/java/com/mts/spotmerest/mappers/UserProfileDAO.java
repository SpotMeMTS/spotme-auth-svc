package com.mts.spotmerest.mappers;

import com.spotme.spring.user.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserProfileDAO extends JpaRepository<UserProfile, UUID> {
    Optional<UserProfile> findByAccount_Id(UUID accountId);

    boolean existsByUsername(String username);
}
