package com.bt.wuziqi.controller;

import com.bt.wuziqi.entity.Response;
import com.bt.wuziqi.entity.reques.UserLoginReques;
import com.bt.wuziqi.entity.response.UserResponse;
import com.bt.wuziqi.service.UserService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user")
public class UserController {
    @Resource(name = "userServiceImpl")
    private UserService userService;

    @RequestMapping("/login")
    public Response login(@RequestBody UserLoginReques reques) {
        return Response.success(userService.login(reques));
    }

    @RequestMapping("/register")
    public Boolean register(@RequestBody UserLoginReques reques) {
        return userService.register(reques);
    }

    @RequestMapping("/getUser")
    public UserResponse getUser(@NotNull int id, HttpSession session){
        return userService.getUser(id, session);
    }
}
