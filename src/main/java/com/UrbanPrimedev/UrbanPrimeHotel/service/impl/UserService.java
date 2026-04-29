package com.UrbanPrimedev.UrbanPrimeHotel.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.UrbanPrimedev.UrbanPrimeHotel.dto.LoginRequest;
import com.UrbanPrimedev.UrbanPrimeHotel.dto.Response;
import com.UrbanPrimedev.UrbanPrimeHotel.dto.UserDTO;
import com.UrbanPrimedev.UrbanPrimeHotel.entity.User;
import com.UrbanPrimedev.UrbanPrimeHotel.exception.OurException;
import com.UrbanPrimedev.UrbanPrimeHotel.repo.UserRepository;
import com.UrbanPrimedev.UrbanPrimeHotel.service.interfac.IUserService;
import com.UrbanPrimedev.UrbanPrimeHotel.utils.JWTUtils;
import com.UrbanPrimedev.UrbanPrimeHotel.utils.Utils;

import java.util.List;

@Service
public class UserService implements IUserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JWTUtils jwtUtils;

    @Autowired
    private AuthenticationManager authenticationManager;

    // ================= REGISTER =================
    @Override
    public Response register(User user) {

        Response response = new Response();

        try {

            if (user.getRole() == null || user.getRole().isBlank()) {
                user.setRole("USER");
            }

            if (userRepository.existsByEmail(user.getEmail())) {
                throw new OurException(user.getEmail() + " Already Exists");
            }

            if (user.getProvider() == null || user.getProvider().isBlank()) {
                user.setProvider("LOCAL");
            }

            if (user.getProvider().equals("LOCAL")) {

                if (user.getPassword() == null || user.getPassword().isBlank()) {
                    throw new OurException("Password is required for local registration");
                }

                user.setPassword(passwordEncoder.encode(user.getPassword()));

            } else if (user.getProvider().equals("GOOGLE")) {

                // Google users do not have password
                user.setPassword("GOOGLE_USER");
            }

            User savedUser = userRepository.save(user);

            UserDTO userDTO = Utils.mapUserEntityToUserDTO(savedUser);

            response.setStatusCode(200);
            response.setUser(userDTO);

        } catch (OurException e) {

            response.setStatusCode(400);
            response.setMessage(e.getMessage());

        } catch (Exception e) {

            response.setStatusCode(500);
            response.setMessage("Error Occurred During User Registration " + e.getMessage());
        }

        return response;
    }

    // ================= NORMAL LOGIN =================
    @Override
    public Response login(LoginRequest loginRequest) {

        Response response = new Response();

        try {

            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getEmail(),
                            loginRequest.getPassword()
                    )
            );

            var user = userRepository.findByEmail(loginRequest.getEmail())
                    .orElseThrow(() -> new OurException("User Not Found"));

            var token = jwtUtils.generateToken(user);

            response.setStatusCode(200);
            response.setToken(token);
            response.setRole(user.getRole());
            response.setExpirationTime("7 Days");
            response.setMessage("Login successful");

        } catch (OurException e) {

            response.setStatusCode(404);
            response.setMessage(e.getMessage());

        } catch (Exception e) {

            response.setStatusCode(500);
            response.setMessage("Error Occurred During User Login " + e.getMessage());
        }

        return response;
    }


    // ================= GOOGLE LOGIN =================
    public Response googleLogin(String email, String name) {

        Response response = new Response();

        try {

            User user;

            // If user already exists
            if (userRepository.existsByEmail(email)) {

                user = userRepository.findByEmail(email)
                        .orElseThrow(() -> new OurException("User Not Found"));

            } else {

                // Auto register Google user
                user = new User();
                user.setEmail(email);
                user.setName(name);
                user.setProvider("GOOGLE");
                user.setPassword("GOOGLE_USER");
                user.setRole("USER");

                user = userRepository.save(user);
            }

            String token = jwtUtils.generateToken(user);

            response.setStatusCode(200);
            response.setToken(token);
            response.setRole(user.getRole());
            response.setExpirationTime("7 Days");
            response.setMessage("Google Login Successful");

        } catch (Exception e) {

            response.setStatusCode(500);
            response.setMessage("Google login failed " + e.getMessage());
        }

        return response;
    }


    // ================= GET ALL USERS =================
    @Override
    public Response getAllUsers() {

        Response response = new Response();

        try {

            List<User> userList = userRepository.findAll();
            List<UserDTO> userDTOList = Utils.mapUserListEntityToUserListDTO(userList);

            response.setStatusCode(200);
            response.setMessage("successful");
            response.setUserList(userDTOList);

        } catch (Exception e) {

            response.setStatusCode(500);
            response.setMessage("Error getting all users " + e.getMessage());
        }

        return response;
    }

    // ================= USER BOOKING HISTORY =================
    @Override
    public Response getUserBookingHistory(String userId) {

        Response response = new Response();

        try {

            User user = userRepository.findById(Long.valueOf(userId))
                    .orElseThrow(() -> new OurException("User Not Found"));

            UserDTO userDTO = Utils.mapUserEntityToUserDTOPlusUserBookingsAndRoom(user);

            response.setStatusCode(200);
            response.setMessage("successful");
            response.setUser(userDTO);

        } catch (OurException e) {

            response.setStatusCode(404);
            response.setMessage(e.getMessage());

        } catch (Exception e) {

            response.setStatusCode(500);
            response.setMessage("Error getting user booking history " + e.getMessage());
        }

        return response;
    }


    // ================= DELETE USER =================
    @Override
    public Response deleteUser(String userId) {

        Response response = new Response();

        try {

            userRepository.findById(Long.valueOf(userId))
                    .orElseThrow(() -> new OurException("User Not Found"));

            userRepository.deleteById(Long.valueOf(userId));

            response.setStatusCode(200);
            response.setMessage("successful");

        } catch (OurException e) {

            response.setStatusCode(404);
            response.setMessage(e.getMessage());

        } catch (Exception e) {

            response.setStatusCode(500);
            response.setMessage("Error deleting user " + e.getMessage());
        }

        return response;
    }


    // ================= GET USER BY ID =================
    @Override
    public Response getUserById(String userId) {

        Response response = new Response();

        try {

            User user = userRepository.findById(Long.valueOf(userId))
                    .orElseThrow(() -> new OurException("User Not Found"));

            UserDTO userDTO = Utils.mapUserEntityToUserDTO(user);

            response.setStatusCode(200);
            response.setMessage("successful");
            response.setUser(userDTO);

        } catch (OurException e) {

            response.setStatusCode(404);
            response.setMessage(e.getMessage());

        } catch (Exception e) {

            response.setStatusCode(500);
            response.setMessage("Error getting user " + e.getMessage());
        }

        return response;
    }


    // ================= GET CURRENT USER =================
    @Override
    public Response getMyInfo(String email) {

        Response response = new Response();

        try {

            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new OurException("User Not Found"));

            UserDTO userDTO = Utils.mapUserEntityToUserDTO(user);

            response.setStatusCode(200);
            response.setMessage("successful");
            response.setUser(userDTO);

        } catch (OurException e) {

            response.setStatusCode(404);
            response.setMessage(e.getMessage());

        } catch (Exception e) {

            response.setStatusCode(500);
            response.setMessage("Error getting user info " + e.getMessage());
        }

        return response;
    }
}