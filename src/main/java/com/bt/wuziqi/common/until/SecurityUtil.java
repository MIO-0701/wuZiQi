package com.bt.wuziqi.common.until;

import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;

import java.util.UUID;

public class SecurityUtil {

    // 密码加密
    public static String encrypt(String password) {
        String silt = UUID.randomUUID().toString().replaceAll("-", "");
        return silt + DigestUtils.md5DigestAsHex((silt + password).getBytes());
    }

    public static Boolean verify(String password, String sqlPassword){
        if(!StringUtils.hasLength(password)){
            return false;
        }
        String silt = sqlPassword.substring(0, 32);
        String md5 = DigestUtils.md5DigestAsHex((silt + password).getBytes());
        return sqlPassword.equals(silt + md5);
    }
}
