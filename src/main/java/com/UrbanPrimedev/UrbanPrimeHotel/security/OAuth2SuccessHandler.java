package com.UrbanPrimedev.UrbanPrimeHotel.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import com.UrbanPrimedev.UrbanPrimeHotel.entity.User;
import com.UrbanPrimedev.UrbanPrimeHotel.repo.UserRepository;
import com.UrbanPrimedev.UrbanPrimeHotel.utils.JWTUtils;

import java.io.IOException;
import java.util.Optional;

@Component
public class OAuth2SuccessHandler implements AuthenticationSuccessHandler {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JWTUtils jwtUtils;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication)
            throws IOException, ServletException {
    	OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();

    	String email = (String) oAuth2User.getAttributes().get("email");
    	String name = (String) oAuth2User.getAttributes().get("name");
    	System.out.println(oAuth2User.getAttributes());
    	if (email == null || email.isBlank()) {
    	    throw new RuntimeException("Google did not return email");
    	}

    	if (name == null || name.isBlank()) {
    	    name = "Google User";
    	}
    	

    	Optional<User> existingUser = userRepository.findByEmail(email);

    	User user;

    	if (existingUser.isPresent()) {
    	    user = existingUser.get();
    	} else {

    	    user = new User();
    	    user.setEmail(email);
    	    user.setName(name);
    	    user.setRole("USER");
    	    user.setProvider("GOOGLE");
    	    user.setPassword("GOOGLE_USER");

    	    userRepository.save(user);
    	}

        String token = jwtUtils.generateToken(user);
        

        

        String redirectUrl = "https://urban-prime-hotel-frontend-wwcn.vercel.app/login?token=" + token;
        response.sendRedirect(redirectUrl);
    }
}
