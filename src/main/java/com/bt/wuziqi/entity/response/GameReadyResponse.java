package com.bt.wuziqi.entity.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GameReadyResponse {
    private String roomId;
    private int thisUserId;
    private int thatUserId;
    private int whiteUserId;
}
