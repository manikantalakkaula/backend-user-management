package com.mkdev.usersmanagementsystem.service;


import com.mkdev.usersmanagementsystem.dto.ReqRes;
import com.mkdev.usersmanagementsystem.entity.OurUsers;
import com.mkdev.usersmanagementsystem.repository.UsersRepo;
import io.jsonwebtoken.Jwts;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Optional;

@Service
public class UsersManagementService {

    @Autowired
    private UsersRepo usersRepo;

    @Autowired
    private JWTUtils jwtUtils;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private PasswordEncoder passwordEncoder;



    public ReqRes register(ReqRes registrationRequest){
        ReqRes resp = new ReqRes();

        try{
            OurUsers ourUser = new OurUsers();
            ourUser.setEmail(registrationRequest.getEmail());
            ourUser.setCity(registrationRequest.getCity());
            ourUser.setRole(registrationRequest.getRole());
            ourUser.setName(registrationRequest.getName());
            ourUser.setPassword(passwordEncoder.encode(registrationRequest.getPassword()));
            OurUsers ourUsersResult = usersRepo.save(ourUser);

            if(ourUsersResult.getId()>0){
              resp.setOurUsers(ourUsersResult);
              resp.setMessage("User saved successfully");
              resp.setStatusCode(200);

            }


        }catch (Exception e){
            resp.setStatusCode(500);
            resp.setError(e.getMessage());
        }
        return  resp;
    }

    public ReqRes login(ReqRes loginRequest){
        ReqRes response = new ReqRes();

        try{
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginRequest.getEmail(),
                    loginRequest.getPassword()));

            var user = usersRepo.findByEmail(loginRequest.getEmail()).orElseThrow();
            var jwt = jwtUtils.generateToken(user);
            var refreshToken = jwtUtils.generateRefreshToken(new HashMap<>(), user);
            response.setStatusCode(200);
            response.setToken(jwt);
            response.setRefreshToken(refreshToken);
            response.setExpirationTime("24Hrs");
            response.setMessage("Successfully Logged In");

        }catch(Exception e){
            response.setStatusCode(500);
            response.setMessage(e.getMessage());
        }
        return  response;
    }

    public ReqRes getAllUsers(){
        ReqRes reqRes = new ReqRes();
        try{
            List<OurUsers> result = usersRepo.findAll();
            if(!result.isEmpty()){
                reqRes.setOurUsersList(result);
                reqRes.setStatusCode(200);
                reqRes.setMessage("Successful");
            }else{
                reqRes.setStatusCode(404);
                reqRes.setMessage("NO user found");
            }
            return reqRes;

        }catch(Exception e){
            reqRes.setStatusCode(500);
            reqRes.setMessage("Error Occurred "+e.getMessage());
            return reqRes;
        }
    }

    public ReqRes getUserById(Integer id){
        ReqRes reqRes = new ReqRes();
        try{
            OurUsers userById = usersRepo.findById(id).orElseThrow(()->new RuntimeException("User not found"));

                reqRes.setOurUsers(userById);
                reqRes.setStatusCode(200);
                reqRes.setMessage("Users with id found successfully ");
            }catch(Exception e) {
            reqRes.setStatusCode(500);
            reqRes.setMessage("Error Occurred " + e.getMessage());
        }
            return reqRes;
    }

    public ReqRes deleteUser(Integer id){
        ReqRes reqRes = new ReqRes();
        try{
            Optional<OurUsers> usersOptional = usersRepo.findById(id);

            if(usersOptional.isPresent()){
                usersRepo.deleteById(id);
                reqRes.setStatusCode(200);
                reqRes.setMessage("User deleted successfully");
            }else{
                reqRes.setStatusCode(404);
                reqRes.setMessage("user not found for deletion");
            }
        }catch(Exception e) {
            reqRes.setStatusCode(500);
            reqRes.setMessage("Error Occurred while deleting user " + e.getMessage());
        }
        return reqRes;
    }

    public  ReqRes updateUser(Integer userId, OurUsers updatedUser){
        ReqRes reqRes = new ReqRes();

        try{
            Optional<OurUsers> usersOptional = usersRepo.findById(userId);
            if(usersOptional.isPresent()){
                OurUsers existingUser = usersOptional.get();
                existingUser.setEmail(updatedUser.getEmail());
                existingUser.setName(updatedUser.getName());
                existingUser.setCity(updatedUser.getCity());
                existingUser.setRole(updatedUser.getRole());

                if(updatedUser.getPassword()!= null && !updatedUser.getPassword().isEmpty()){
                    existingUser.setPassword(passwordEncoder.encode(updatedUser.getPassword()));
                }

                OurUsers ourUsers=usersRepo.save(existingUser);
                reqRes.setOurUsers(ourUsers);
                reqRes.setStatusCode(200);
                reqRes.setMessage("User updated successfully");
            }else{
                reqRes.setStatusCode(404);
                reqRes.setMessage("User not found for update");
            }
        }catch(Exception e){
            reqRes.setStatusCode(500);
            reqRes.setMessage("Error occurred while updating user");
        }
        return  reqRes;
    }

    public ReqRes getMyInfo(String email){
        ReqRes reqRes = new ReqRes();

        try{
            Optional<OurUsers> userOptional = usersRepo.findByEmail(email);

            if(userOptional.isPresent()){
                reqRes.setOurUsers(userOptional.get());
                reqRes.setStatusCode(200);
                reqRes.setMessage("successful");
            }else{
                reqRes.setStatusCode(404);
                reqRes.setMessage("user not found for update");
            }
        }catch(Exception e) {
            reqRes.setStatusCode(500);
            reqRes.setMessage("Error Occurred while getting user info " + e.getMessage());
        }
        return reqRes;


    }

}
