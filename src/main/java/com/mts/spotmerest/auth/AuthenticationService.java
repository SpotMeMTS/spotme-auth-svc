package com.mts.spotmerest.auth;

import com.mts.spotmerest.configs.JwtService;
import com.mts.spotmerest.mappers.UserDAO;
import com.mts.spotmerest.mappers.UserProfileDAO;
import com.spotme.spring.user.Role;
import com.spotme.spring.user.UserAccount;
import com.spotme.spring.user.UserProfile;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final UserDAO userDAO;

    private final UserProfileDAO userProfileDAO;

    private final PasswordEncoder passwordEncoder;

    private final JwtService jwtService;

    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthenticationResponse register(RegisterRequest request) {
        if (userDAO.existsByEmail(request.getEmail())) {
            return AuthenticationResponse.builder()
                    .message("Email is already registered")
                    .code(409L)
                    .build();
        }
        if (userDAO.existsByUsername(request.getUsername())) {
            return AuthenticationResponse.builder()
                    .message("Username is already registered")
                    .code(409L)
                    .build();
        }

        UserAccount account = userDAO.save(new UserAccount(
                request.getUsername(),
                request.getEmail().toLowerCase(),
                request.getFirstname(),
                request.getLastname(),
                passwordEncoder.encode(request.getPassword()),
                Role.USER
        ));
        userProfileDAO.save(UserProfile.forRegistration(
                account,
                request.getFirstname() + " " + request.getLastname()
        ));

        return AuthenticationResponse.builder()
                .access_token(jwtService.generateToken(claimsFor(account), account))
                .code(201L)
                .build();
    }

    public AuthenticationResponse authenticate(AuthenticationRequest request) {
//        System.out.println("auth service authenticate: "+ request.getEmail());
        AuthenticationResponse authenticationResponse; //means username and password are correct
        UsernamePasswordAuthenticationToken authenticationToken=new UsernamePasswordAuthenticationToken(
                request.getEmail(),
                request.getPassword()
        );
        System.out.println("Successful new token: "+ authenticationToken.getName());//means username and password are correct
            authenticationManager.authenticate(authenticationToken);
        var user = userDAO.findByEmail(request.getEmail())
                .orElseThrow();
        var jwtToken = jwtService.generateToken(claimsFor(user), user);
        return AuthenticationResponse.builder()
                .access_token(jwtToken)
                .build();
    }

    private Map<String, Object> claimsFor(UserAccount account) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("sub", account.getEmail());
        claims.put("uuid", account.getId().toString());
        claims.put("email", account.getEmail());
        claims.put("roles", account.getAuthorities().stream()
                .map(authority -> authority.getAuthority())
                .toList());
        return claims;
    }

    public Date getCurrentTime(){
        DateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
        Date date = new Date();
        System.out.println(dateFormat.format(date));
        return date;
    }
}
