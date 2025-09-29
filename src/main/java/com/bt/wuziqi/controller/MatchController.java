package com.bt.wuziqi.controller;

import com.bt.wuziqi.common.constant.Contstant;
import com.bt.wuziqi.entity.game.MatchMap;
import com.bt.wuziqi.entity.Response;
import com.bt.wuziqi.entity.game.Matcher;
import com.bt.wuziqi.entity.response.UserResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

@Slf4j
@Component
public class MatchController extends TextWebSocketHandler {

    @Autowired
    private MatchMap matchMap;
    @Autowired
    private Matcher matcher;

    ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {// 建立连接
        UserResponse userInfo =(UserResponse) session.getAttributes().get(Contstant.SESSION_USERNAME);
        log.info("用户{}登录成功", userInfo.getUsername());
        if(matchMap.get(userInfo.getId())!=null||matchMap.getInRoom(userInfo.getId())!=null){
            session.sendMessage(new TextMessage(objectMapper.writeValueAsString(Response.error("请勿重复登录"))));
            log.info("用户{}多开", userInfo.getUsername());
            session.close();
            return;
        }
        matchMap.login(userInfo.getId(), session);
        session.sendMessage(new TextMessage(objectMapper.writeValueAsString(Response.success(true))));
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        log.info("被调用");
        UserResponse userInfo =(UserResponse) session.getAttributes().get(Contstant.SESSION_USERNAME);
        Response response = objectMapper.readValue(message.getPayload(), Response.class);
        if("startMatch".equals(response.getData())){
            log.info("用户{}开始匹配", userInfo.getUsername());
            matcher.add(userInfo);
            // TODO: 匹配
        }else if("stopMatch".equals(response.getData())){
            log.info("用户{}停止匹配", userInfo.getUsername());
            matcher.remove(userInfo);
            // TODO: 停止匹配
        }else{
            session.sendMessage(new TextMessage(objectMapper.writeValueAsString(Response.error("无此选项"))));
        }
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {// 错误
        log.info("handleTransportError被调用");
        UserResponse userInfo =(UserResponse) session.getAttributes().get(Contstant.SESSION_USERNAME);
        log.info("用户{}断开连接", userInfo.getUsername());
        matchMap.del(userInfo.getId());
        if(matchMap.getInRoom(userInfo.getId())!=null){
            matchMap.delInRoom(userInfo.getId());
        }
        matcher.remove(userInfo);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {// 关闭连接
        UserResponse userInfo =(UserResponse) session.getAttributes().get(Contstant.SESSION_USERNAME);
        if(session!=matchMap.get(userInfo.getId())){
            return;
        }
        log.info("用户{}断开连接", userInfo.getUsername());
        matchMap.del(userInfo.getId());
        if(matchMap.getInRoom(userInfo.getId())!=null){
            matchMap.delInRoom(userInfo.getId());
        }
        matcher.remove(userInfo);
    }
}
