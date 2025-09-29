package com.bt.wuziqi.entity.game;

import com.bt.wuziqi.WuZiQiApplication;
import com.bt.wuziqi.common.constant.Contstant;
import com.bt.wuziqi.common.until.BeanTransUntil;
import com.bt.wuziqi.entity.Response;
import com.bt.wuziqi.entity.UserInfo;
import com.bt.wuziqi.entity.reques.GameReques;
import com.bt.wuziqi.entity.response.GameResponse;
import com.bt.wuziqi.entity.response.UserResponse;
import com.bt.wuziqi.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.beans.Transient;
import java.io.IOException;
import java.util.UUID;

@Data
@Slf4j
public class Room {
    private String roomId;
    private UserResponse user1;
    private UserResponse user2;
    private int whiteUserId;
    private int[][] map;// 棋盘
    private MatchMap matchMap;  // 在线表
    private RoomConfig roomConfig;// 房间控制器
    private ObjectMapper objectMapper = new ObjectMapper();
    private UserService userService;


    public Room(){
        roomId= UUID.randomUUID().toString();
        map=new int[Contstant.MAP_SIZE][Contstant.MAP_SIZE];
        matchMap = WuZiQiApplication.context.getBean(MatchMap.class);
        roomConfig = WuZiQiApplication.context.getBean(RoomConfig.class);
        userService = WuZiQiApplication.context.getBean(UserService.class);
    }

    @Transactional
    public void gameSet(GameReques gameReques) {
        if(gameReques.getCol()==-1||gameReques.getRow()==-1){
            log.info("有人认输"+gameReques.getUserId());
            try {// 认输之后，将数据库修改，并且通知一方
                GameResponse gameResponse = BeanTransUntil.transGameResponse(gameReques);
                WebSocketSession session1 = matchMap.getInRoom(user1.getId());
                WebSocketSession session2 = matchMap.getInRoom(user2.getId());
                UserResponse userInfo2 = (UserResponse) session2.getAttributes().get(Contstant.SESSION_USERNAME);
                UserResponse userInfo1 = (UserResponse)session1.getAttributes().get(Contstant.SESSION_USERNAME);
                gameResponse.setWinId(gameReques.getUserId()==user1.getId()?user2.getId():user1.getId());
                winAfter(userInfo1, userInfo2, gameResponse.getWinId());
                session1.getAttributes().put(Contstant.WIN_ID,gameResponse.getWinId());
                session2.getAttributes().put(Contstant.WIN_ID,gameResponse.getWinId());
                matchMap.getInRoom(gameReques.getUserId()==user1.getId()?user2.getId():user1.getId()).sendMessage(new TextMessage(objectMapper.writeValueAsString(Response.success(gameResponse))));
            } catch (IOException e) {
                log.error(e.getMessage());
            }catch (Exception e) {
                log.error(e.getMessage());
            }
            return;
        }
        if(map[gameReques.getCol()][gameReques.getRow()]!=0){// 违规位置
            return;
        }
        GameResponse gameResponse = BeanTransUntil.transGameResponse(gameReques);
        if(user1==null&&user2!=null){// 两人都断开链接
            try {
               gameResponse.setUserId(user2.getId());
                matchMap.getInRoom(user2.getId()).sendMessage(new TextMessage(objectMapper.writeValueAsString(Response.success(gameResponse))));
            } catch (IOException e) {
                log.error(e.getMessage());
            }
        }
        if(gameReques.getUserId()==user1.getId()){
            map[gameReques.getCol()][gameReques.getRow()]=1;
        }
        if(user1!=null&&user2==null){// 一人断开链接，便会判负
            try {
                gameResponse.setUserId(user1.getId());
                matchMap.getInRoom(user1.getId()).sendMessage(new TextMessage(objectMapper.writeValueAsString(Response.success(gameResponse))));
            } catch (IOException e) {
                log.error(e.getMessage());
            }
        }
        if(gameReques.getUserId()==user2.getId()){
            map[gameReques.getCol()][gameReques.getRow()]=2;
        }
        int winId=win();
        gameResponse.setWinId(winId);
        WebSocketSession session1;
        WebSocketSession session2;
        try {
            session1 = matchMap.getInRoom(user1.getId());
            session2 = matchMap.getInRoom(user2.getId());
        } catch (Exception e) {
            return;
        }
        if(winId!=0){// 如果出现胜利者，便会修改数据库
            session1.getAttributes().put(Contstant.WIN_ID,winId);
            session2.getAttributes().put(Contstant.WIN_ID,winId);
            UserResponse userInfo1 = (UserResponse) session1.getAttributes().get(Contstant.SESSION_USERNAME);
            UserResponse userInfo2 = (UserResponse) session2.getAttributes().get(Contstant.SESSION_USERNAME);
            winAfter(userInfo1, userInfo2, winId);
        }
        if(session1 == null){
            gameResponse.setWinId(user2.getId());
            try {
                session2.sendMessage(new TextMessage(objectMapper.writeValueAsString(Response.success(gameResponse))));
            } catch (IOException e) {
                log.error(e.getMessage());
            }
        }
        if(session2 == null){
            gameResponse.setWinId(user1.getId());
            try {
                session1.sendMessage(new TextMessage(objectMapper.writeValueAsString(Response.success(gameResponse))));
            } catch (IOException e) {
                log.error(e.getMessage());
            }
        }

        try {
            session1.sendMessage(new TextMessage(objectMapper.writeValueAsString(Response.success(gameResponse))));
            session2.sendMessage(new TextMessage(objectMapper.writeValueAsString(Response.success(gameResponse))));
            log.info("推送:"+gameResponse);
        } catch (IOException e) {
            log.error(e.getMessage());
        }

    }

    private void winAfter(UserResponse userInfo1, UserResponse userInfo2, int winId){// 胜利判断
        UserInfo user01= BeanTransUntil.transUserInfo(userInfo1);
        UserInfo user02= BeanTransUntil.transUserInfo(userInfo2);
        if(winId==user1.getId()){
            user01.setScore(user01.getScore()+Contstant.WIN_SCORE);
            user01.setWinCount(user01.getWinCount()+1);
            user01.setTotalCount(user01.getTotalCount()+1);
            user02.setScore(user02.getScore()-Contstant.LOSE_SCORE);
            user02.setTotalCount(user02.getTotalCount()+1);
        }else if(winId==user2.getId()){
            user02.setScore(user02.getScore()+Contstant.WIN_SCORE);
            user02.setWinCount(user02.getWinCount()+1);
            user02.setTotalCount(user02.getTotalCount()+1);
            user01.setScore(user01.getScore()-Contstant.LOSE_SCORE);
            user01.setTotalCount(user01.getTotalCount()+1);
        }else {
            return;
        }
        userService.updateUserInfo(user01);
        userService.updateUserInfo(user02);
    }

    private int win() {
        // 检查所有可能的五子连线
        for (int i = 0; i < Contstant.MAP_SIZE; i++) {
            for (int j = 0; j < Contstant.MAP_SIZE; j++) {
                if (map[i][j] != 0) {
                    // 检查横向
                    if (j + 4 < Contstant.MAP_SIZE && 
                        map[i][j] == map[i][j+1] && 
                        map[i][j] == map[i][j+2] && 
                        map[i][j] == map[i][j+3] && 
                        map[i][j] == map[i][j+4]) {
                        return map[i][j] == 1 ? user1.getId() : user2.getId();
                    }
                    // 检查纵向
                    if (i + 4 < Contstant.MAP_SIZE && 
                        map[i][j] == map[i+1][j] && 
                        map[i][j] == map[i+2][j] && 
                        map[i][j] == map[i+3][j] && 
                        map[i][j] == map[i+4][j]) {
                        return map[i][j] == 1 ? user1.getId() : user2.getId();
                    }
                    // 检查右下对角线
                    if (i + 4 < Contstant.MAP_SIZE && j + 4 < Contstant.MAP_SIZE &&
                        map[i][j] == map[i+1][j+1] && 
                        map[i][j] == map[i+2][j+2] && 
                        map[i][j] == map[i+3][j+3] && 
                        map[i][j] == map[i+4][j+4]) {
                        return map[i][j] == 1 ? user1.getId() : user2.getId();
                    }
                    // 检查左下对角线
                    if (i + 4 < Contstant.MAP_SIZE && j - 4 >= 0 &&
                        map[i][j] == map[i+1][j-1] && 
                        map[i][j] == map[i+2][j-2] && 
                        map[i][j] == map[i+3][j-3] && 
                        map[i][j] == map[i+4][j-4]) {
                        return map[i][j] == 1 ? user1.getId() : user2.getId();
                    }
                }
            }
        }
        // 检查是否平局（棋盘已满）
        boolean isFull = true;
        for (int i = 0; i < Contstant.MAP_SIZE; i++) {
            for (int j = 0; j < Contstant.MAP_SIZE; j++) {
                if (map[i][j] == 0) {
                    isFull = false;
                    break;
                }
            }
            if (!isFull) break;
        }
        if (isFull) {
            return -1; // 平局
        }
        return 0; // 游戏继续
    }

}
