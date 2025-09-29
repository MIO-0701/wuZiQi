package com.bt.wuziqi.entity.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class GameResponse {
    private String message;
    private int userId;
    private int row;
    private int col;
    private int winId;
}
