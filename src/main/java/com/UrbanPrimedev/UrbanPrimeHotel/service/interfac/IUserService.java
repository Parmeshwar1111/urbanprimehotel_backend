package com.UrbanPrimedev.UrbanPrimeHotel.service.interfac;

import com.UrbanPrimedev.UrbanPrimeHotel.dto.LoginRequest;
import com.UrbanPrimedev.UrbanPrimeHotel.dto.Response;
import com.UrbanPrimedev.UrbanPrimeHotel.entity.User;

public interface IUserService {
    Response register(User user);

    Response login(LoginRequest loginRequest);

    Response getAllUsers();

    Response getUserBookingHistory(String userId);

    Response deleteUser(String userId);

    Response getUserById(String userId);

    Response getMyInfo(String email);

}