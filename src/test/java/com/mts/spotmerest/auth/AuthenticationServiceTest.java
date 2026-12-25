package com.mts.spotmerest.auth;

import com.mts.spotmerest.mappers.UserDAO;
import com.mts.spotmerest.mappers.UserProfileDAO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class AuthenticationServiceTest {
    @Autowired
    private AuthenticationService service;

    @Autowired
    private UserDAO userDAO;

    @Autowired
    private UserProfileDAO profileDAO;

    @Test
    void registrationCreatesAccountAndInitialProfile() {
        RegisterRequest request = new RegisterRequest(
                "Alex", "Morgan", "alexm", "alex@example.com", "a-long-password"
        );

        AuthenticationResponse response = service.register(request);

        var account = userDAO.findByEmail("alex@example.com").orElseThrow();
        assertThat(response.getCode()).isEqualTo(201L);
        assertThat(profileDAO.findByAccount_Id(account.getId())).isPresent();
    }

    @Test
    void duplicateEmailReturnsConflictWithoutNewProfile() {
        RegisterRequest request = new RegisterRequest(
                "Sam", "Taylor", "samt", "sam@example.com", "a-long-password"
        );
        service.register(request);
        long profileCount = profileDAO.count();

        AuthenticationResponse response = service.register(request);

        assertThat(response.getCode()).isEqualTo(409L);
        assertThat(profileDAO.count()).isEqualTo(profileCount);
    }
}
