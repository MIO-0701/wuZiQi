package com.bt.wuziqi.entity.response;

import lombok.Data;

@Data
public class UserResponse {
    private int id;
    private String username;
    private int score;
    private int totalCount;
    private int winCount;
}
