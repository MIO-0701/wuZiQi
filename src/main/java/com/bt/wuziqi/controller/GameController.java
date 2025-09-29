package com.bt.wuziqi.controller;

import com.bt.wuziqi.common.constant.Contstant;
import com.bt.wuziqi.common.until.BeanTransUntil;
import com.bt.wuziqi.entity.Response;
import com.bt.wuziqi.entity.UserInfo;
import com.bt.wuziqi.entity.game.MatchMap;
import com.bt.wuziqi.entity.game.Room;
import com.bt.wuziqi.entity.game.RoomConfig;
import com.bt.wuziqi.entity.reques.GameReques;
import com.bt.wuziqi.entity.response.GameReadyResponse;
import com.bt.wuziqi.entity.response.GameResponse;
import com.bt.wuziqi.entity.response.UserResponse;
import com.bt.wuziqi.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;

@Slf4j
@Component
public class GameController extends TextWebSocketHandler {

    private ObjectMapper objectMapper = new ObjectMapper();
    @Autowired
    private RoomConfig roomConfig;
    @Autowired
    private MatchMap matchMap;
    @Resource(name = "userServiceImpl")
    private UserService userService;


    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        UserResponse userInfo =(UserResponse) session.getAttributes().get(Contstant.SESSION_USERNAME);
        // TODO判断是否多开
        if(matchMap.get(userInfo.getId())!=null||matchMap.getInRoom(userInfo.getId())!=null){
            session.sendMessage(new TextMessage(objectMapper.writeValueAsString(Response.error("请勿重复登录"))));
            session.close();
        }
        matchMap.addInRoom(userInfo.getId(),session);//上线游戏

        Room room = roomConfig.getRoomByUserId(userInfo.getId());
        synchronized ( room) {
            if (room.getUser1() == null) {
                log.info("用户1{}进入房间", userInfo.getUsername());
                room.setUser1(userInfo);
                room.setWhiteUserId(userInfo.getId());
                return;
            }
            else if (room.getUser2() == null) {
                log.info("用户2{}进入房间", userInfo.getUsername());
                room.setUser2(userInfo);
                noticeGameReady(room, room.getUser1(), room.getUser2());
                noticeGameReady(room, room.getUser2(), room.getUser1());
                return;
            }
        }
        session.sendMessage(new TextMessage(objectMapper.writeValueAsString(Response.error("房间已满"))));
    }

    private void noticeGameReady(Room room, UserResponse thisUser, UserResponse thatUser) {
        GameReadyResponse gameReadyResponse = new GameReadyResponse(room.getRoomId(),thisUser.getId(),thatUser.getId(),room.getWhiteUserId());
        try {
            matchMap.getInRoom(thisUser.getId()).sendMessage(new TextMessage(objectMapper.writeValueAsString(Response.success(gameReadyResponse))));
        } catch (IOException e) {
           log.error("用户{}发送消息失败",thisUser.getUsername());
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        GameReques gameReques = objectMapper.readValue(message.getPayload(), GameReques.class);
        Room room = roomConfig.getRoomByUserId(((UserResponse)session.getAttributes().get(Contstant.SESSION_USERNAME)).getId());
        if (room == null){
            session.sendMessage(new TextMessage(objectMapper.writeValueAsString(Response.error("未进行匹配"))));
        }
        room.gameSet(gameReques);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        UserResponse userInfo =(UserResponse) session.getAttributes().get(Contstant.SESSION_USERNAME);
        try {
            if(session!=matchMap.getInRoom(userInfo.getId())){
            log.info("用户{}多开", userInfo.getUsername());
            return;
            }
            if (matchMap.get(userInfo.getId())!= null) {
                matchMap.del(userInfo.getId());
            }
            if (matchMap.getInRoom(userInfo.getId())!= null) {
                matchMap.delInRoom(userInfo.getId());
            }
            if(roomConfig.getRoomByUserId(userInfo.getId())!=null) {
                Room room = roomConfig.getRoomByUserId(userInfo.getId());
                roomConfig.removeRoom(roomConfig.getRoomByUserId(userInfo.getId()).getRoomId());

                UserResponse user2 = killGameAfter(room, userInfo);
                if(session.getAttributes().get(Contstant.WIN_ID)==null){
                    winAfter(userInfo, user2);
                }
            }
        }catch (NullPointerException e){
            return;
        }

    }

    private UserResponse killGameAfter(Room room, UserResponse userInfo) {
        UserResponse userResponse1 ;
            if(userInfo.getId()==room.getUser1().getId()){
                userResponse1 = room.getUser2();
            }else{
                userResponse1 = room.getUser1();
            }
            try {
                matchMap.getInRoom(userResponse1.getId()).sendMessage(new TextMessage(objectMapper.writeValueAsString(Response.success(new GameResponse("", userInfo.getId(),-1,-1,userResponse1.getId())))));
            }catch (IOException e){
                log.error("用户{}发送消息失败",userResponse1.getUsername());
            }
            return userResponse1;
    }
    @Transactional
    public void winAfter(UserResponse userInfo1, UserResponse userInfo2){
        UserInfo user1 = BeanTransUntil.transUserInfo(userInfo1);
        UserInfo user2 = BeanTransUntil.transUserInfo(userInfo2);
        user1.setScore(user1.getScore()-Contstant.LOSE_SCORE);
        user1.setTotalCount(user1.getTotalCount()+1);
        user2.setScore(user2.getScore()+Contstant.WIN_SCORE);
        user2.setWinCount(user2.getWinCount()+1);
        user2.setTotalCount(user2.getTotalCount()+1);
        userService.updateUserInfo(user1);
        userService.updateUserInfo(user2);
    }


    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {

        UserResponse userInfo =(UserResponse) session.getAttributes().get(Contstant.SESSION_USERNAME);
        log.error("用户{}异常", userInfo.getUsername());
        try {
            if(session!=matchMap.getInRoom(userInfo.getId())){
            return;
            }
            if (matchMap.get(userInfo.getId())!= null) {
                matchMap.del(userInfo.getId());
            }
            if (matchMap.getInRoom(userInfo.getId())!= null) {
                matchMap.delInRoom(userInfo.getId());
            }
            if(roomConfig.getRoomByUserId(userInfo.getId())!=null) {
                Room room = roomConfig.getRoomByUserId(userInfo.getId());
                roomConfig.removeRoom(roomConfig.getRoomByUserId(userInfo.getId()).getRoomId());
                UserResponse user2 = killGameAfter(room, userInfo);
                if(session.getAttributes().get(Contstant.WIN_ID)==null){
                    winAfter(userInfo, user2);
                }
            }
        }catch (NullPointerException e){
            return;
        }

    }


}
