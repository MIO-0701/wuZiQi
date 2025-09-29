package com.bt.wuziqi.common.constant;

import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;

public class Contstant {
    public static final String TOKEN_NAME = "userSession";
    public static final int DELETE_FLAG_YES = 1;
    public static final int DELETE_FLAG_NO = 0;
    public final static String SECRECT = "your-64-byte-secret-key-here-requires-at-least-64-characters-for-hs512-algorithm-security";
    public final static SecretKey KEY= Keys.hmacShaKeyFor(SECRECT.getBytes());//密钥
    public static final int EXPIRE_TIME = 1*24*60*60*1000;
    public static final int SCORE = 1000 ;
    public static final String SESSION_USERNAME = "user";
    public static final int MAP_SIZE=15;
    public static final String WIN_ID="winId";
    public static final int WIN_SCORE=100;
    public static final int LOSE_SCORE=80;
}
