package com.bt.wuziqi.enums;

public enum ResponseEnum {
    SUCCESS(200),
    NOLOGIN(401),
    NOTFOUND(404),
    ERROR(500);

    public int code;


    private ResponseEnum(int code) {
        this.code = code;
    }
}
