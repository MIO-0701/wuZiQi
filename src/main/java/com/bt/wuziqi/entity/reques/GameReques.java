package com.bt.wuziqi.entity.reques;

import lombok.Data;

@Data
public class GameReques {
    private String message;
    private int userId;
    private int row;
    private int col;
}
