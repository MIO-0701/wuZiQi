package com.bt.wuziqi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.bt.wuziqi.common.constant.Contstant;
import com.bt.wuziqi.common.until.BeanTransUntil;
import com.bt.wuziqi.common.until.JwtUntil;
import com.bt.wuziqi.common.until.SecurityUtil;
import com.bt.wuziqi.entity.UserInfo;
import com.bt.wuziqi.entity.reques.UserLoginReques;
import com.bt.wuziqi.entity.response.UserLoginResponse;
import com.bt.wuziqi.entity.response.UserResponse;
import com.bt.wuziqi.mapper.UserMapper;
import com.bt.wuziqi.service.UserService;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class UserServiceImpl implements UserService {
    @Autowired
    UserMapper userMapper;

    @Override
    public UserLoginResponse login(UserLoginReques reques) {
        log.info("用户登录：{}", reques);
        UserInfo userInfo = userMapper.selectOne(
                new LambdaQueryWrapper<UserInfo>().eq(UserInfo::getUsername, reques.getUsername())
                        .eq(UserInfo::getDeleteFlag, Contstant.DELETE_FLAG_NO)
        );
        if(SecurityUtil.verify(reques.getPassword(), userInfo.getPassword())){
            return  new UserLoginResponse(userInfo.getId(),JwtUntil.createJwt(BeanTransUntil.userMap(userInfo)));
        }
        return null;
    }

    @Override
    public Boolean register(UserLoginReques reques) {
        UserInfo userInfo = BeanTransUntil.transUserInfo(reques);
        userInfo.setScore(Contstant.SCORE);
        userInfo.setPassword(SecurityUtil.encrypt(reques.getPassword()));
        userInfo.setTotalCount(0);
        userInfo.setWinCount(0);
        if(userMapper.selectOne(new LambdaQueryWrapper<UserInfo>()
                .eq(UserInfo::getUsername, reques.getUsername())
                .eq(UserInfo::getDeleteFlag, Contstant.DELETE_FLAG_NO))!=null) {


            if (reques.getUsername() == userMapper.selectOne(new LambdaQueryWrapper<UserInfo>()
                    .eq(UserInfo::getUsername, reques.getUsername())
                    .eq(UserInfo::getDeleteFlag, Contstant.DELETE_FLAG_NO)).getUsername()) {
                return false;
            }
        }
        int insert = userMapper.insert(userInfo);
        if (insert > 0) {
            return true;
        }
        return false;
    }

    @Override
    public UserResponse getUser(int id, HttpSession session) {
        log.info("获取用户：{}", id);
        UserInfo userInfo =getUserInfoById(id);
        if(userInfo == null){
            throw new RuntimeException("用户不存在");
        }
        UserResponse userResponse = BeanTransUntil.transUserResponse(userInfo);
        log.info("用户：{}", userResponse);
        session.setAttribute(Contstant.SESSION_USERNAME, userResponse);
        return userResponse;
    }

    @Override
    public UserInfo getUserInfoById(int id) {
        return userMapper.selectOne(new LambdaQueryWrapper<UserInfo>().eq(UserInfo::getId, id).eq(UserInfo::getDeleteFlag, Contstant.DELETE_FLAG_NO));
    }

    @Override
    public void updateUserInfo(UserInfo userInfo) {
        userMapper.update(userInfo, new QueryWrapper<UserInfo>().eq("id", userInfo.getId()));
    }
}
