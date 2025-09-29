package com.bt.wuziqi.entity;

import com.bt.wuziqi.enums.ResponseEnum;
import lombok.Data;

@Data
public class Response<T> {
    private Integer code;
    private String message;
    private T data;

    public static <T> Response<T> success(T data) {
    	Response<T> response = new Response<>();
    	response.setCode(ResponseEnum.SUCCESS.code);
    	response.setData(data);
    	return response;
    }

    public static <T> Response<T> error(String  message) {
    	Response<T> response = new Response<>();
    	response.setCode(ResponseEnum.ERROR.code);
    	response.setMessage(message);
    	return response;
    }

	public static <T> Response<T> noLogin(){
		Response<T> response = new Response<>();
    	response.setCode(ResponseEnum.NOLOGIN.code);
    	response.setMessage("未登录");
    	return response;
	}
}
