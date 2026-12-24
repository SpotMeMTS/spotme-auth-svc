package com.mts.spotmerest.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class RegisterRequest {
    @NotBlank
    @Size(min = 1, max = 80)
    private String firstname;

    @NotBlank
    @Size(min = 1, max = 80)
    private String lastname;

    @NotBlank
    @Size(min = 3, max = 80)
    private String username;

    @Email
    @NotBlank
    private String email;

    @NotBlank
    @Size(min = 12, max = 128)
    private String password;

    public RegisterRequest(String firstname, String lastname, String username,
                           String email, String password) {
        this.firstname = firstname;
        this.lastname = lastname;
        this.username = username;
        this.email = email;
        this.password = password;
    }
}
