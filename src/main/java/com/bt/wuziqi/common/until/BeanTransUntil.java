package com.bt.wuziqi.common.until;

import com.bt.wuziqi.entity.UserInfo;
import com.bt.wuziqi.entity.reques.GameReques;
import com.bt.wuziqi.entity.reques.UserLoginReques;
import com.bt.wuziqi.entity.response.GameResponse;
import com.bt.wuziqi.entity.response.UserResponse;
import com.fasterxml.jackson.databind.util.BeanUtil;
import org.springframework.beans.BeanUtils;

import java.util.HashMap;
import java.util.Map;

public class BeanTransUntil {
    public static UserInfo transUserInfo(UserLoginReques reques){
        UserInfo userInfo = new UserInfo();
        BeanUtils.copyProperties(reques, userInfo);
        return userInfo;
    }

    public static UserResponse transUserResponse(UserInfo userInfo){
        UserResponse userResponse = new UserResponse();
        BeanUtils.copyProperties(userInfo, userResponse);
        return userResponse;
    }

    public static UserInfo transUserInfo(UserResponse userResponse){
        UserInfo userInfo = new UserInfo();
        BeanUtils.copyProperties(userResponse, userInfo);
        return userInfo;
    }

    public static Map<String,Object> userMap(UserInfo userInfo){
        Map<String,Object> map = new HashMap<>();
        map.put("id",userInfo.getId());
        return map;
    }

    public static GameResponse transGameResponse(GameReques gameReques){
        GameResponse gameResponse = new GameResponse();
        BeanUtils.copyProperties(gameReques, gameResponse);
        return gameResponse;
    }
}
