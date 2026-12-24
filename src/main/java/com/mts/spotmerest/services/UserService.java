package com.mts.spotmerest.services;

import com.mts.spotmerest.mappers.UserDAO;
import com.spotme.spring.user.UserAccount;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {

    private final UserDAO userDAO;


    public UserService(UserDAO userDAO){
        this.userDAO = userDAO;
    }

    public List<UserAccount> getUsers(Authentication auth) {
        List<UserAccount> users= new ArrayList<>();
        if(hasRole("ADMIN",auth)){
            users = userDAO.findAll();
        }
        return users;
    }

    public Optional<UserAccount> getUserByEmail(String usrEmail){
        return userDAO.findByEmail(usrEmail);
    }

    public Optional<UserAccount> getUserByID(UUID id){
        return userDAO.findById(id);
    }

    public List<String> getEmails(Authentication auth) throws Exception {
        List<String> emails = new ArrayList<>();
        List<UserAccount> user = getUsers(auth);
        for(int i=0; i<emails.size();i++){
            String temp = user.get(i).getEmail();
            emails.add(temp);
        }
        return emails;
    }

    public void addNewUser(UserAccount user) {
        Optional<UserAccount> userByUserName= userDAO
                .findByUsername(user.getLoginName());
        if(userByUserName.isPresent()){
            throw new IllegalStateException("Email taken");
        }
        userDAO.save(user);
    }

    public void deleteUser(UUID id) {
     boolean exists =userDAO.existsById(id);
     if(!exists){
         throw new IllegalStateException("User with id "+ id+ "does not exist");
     }else{
         userDAO.deleteById(id);
        }
     }

    public String getEmail(String email) {
        Optional<UserAccount> userByUserEmail= userDAO
                .findByEmail(email);
        if(userByUserEmail.isPresent()){
            System.out.println("Email found");
        }else{
            System.out.println("Could not find email");
        }
        return userByUserEmail.orElseThrow().getEmail();
    }

    public String getFirstName(String email){
        return getUserByEmail(email).orElseThrow().getFirstName();
    }
    public Boolean getStatus(String email){
        return getUserByEmail(email).orElseThrow().isEnabled();
    }


    private boolean hasRole(String role, Authentication authentication) {

        boolean hasUserRole = authentication.getAuthorities().stream()
                .anyMatch(r -> r.getAuthority().equals("ADMIN"));
        return hasUserRole;
    }


}
