package com.bt.wuziqi.common.until;

import com.bt.wuziqi.common.constant.Contstant;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

import java.util.Map;

public class JwtUntil {
    public static String createJwt(Map<String,Object> map){
        return Jwts.builder().
                setClaims(map).
                signWith(Contstant.KEY,SignatureAlgorithm.HS512).
                setExpiration(new java.util.Date(System.currentTimeMillis() + Contstant.EXPIRE_TIME)).
                compact();
    }

    public static Boolean isJwtTrue(String token) {
        JwtParser jwtParser = Jwts.parserBuilder().setSigningKey(Contstant.KEY).build();
        try {
            Claims body = jwtParser.parseClaimsJws(token).getBody();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
