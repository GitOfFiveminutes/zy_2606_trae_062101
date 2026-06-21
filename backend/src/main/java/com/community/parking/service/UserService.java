package com.community.parking.service;

import com.community.parking.dto.UserLoginDTO;
import com.community.parking.dto.UserRegisterDTO;
import com.community.parking.entity.User;

import java.util.Map;

public interface UserService {

    void register(UserRegisterDTO dto);

    Map<String, Object> login(UserLoginDTO dto);

    User getUserInfo(Long userId);
}
