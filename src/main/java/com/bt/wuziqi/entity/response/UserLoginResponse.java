package com.bt.wuziqi.entity.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class UserLoginResponse {
    private int id;
    private String token;
}
