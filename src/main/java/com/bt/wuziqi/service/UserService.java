package com.bt.wuziqi.service;

import com.bt.wuziqi.entity.UserInfo;
import com.bt.wuziqi.entity.reques.UserLoginReques;
import com.bt.wuziqi.entity.response.UserLoginResponse;
import com.bt.wuziqi.entity.response.UserResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.constraints.NotNull;

public interface UserService {
    UserLoginResponse login(UserLoginReques reques);

    Boolean register(UserLoginReques reques);

    UserResponse getUser(@NotNull int id, HttpSession session);

    UserInfo getUserInfoById(int id);

    void updateUserInfo(UserInfo userInfo);
}
