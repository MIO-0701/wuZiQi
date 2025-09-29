package com.bt.wuziqi.entity.game;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Component
public class MatchMap {
    private ConcurrentMap<Integer, WebSocketSession> userMap= new ConcurrentHashMap<>();// 是否在大厅在线

    private ConcurrentMap<Integer, WebSocketSession> roomMap= new ConcurrentHashMap<>();// 游戏在线

    public Boolean login (int id,WebSocketSession reques){
        return userMap.put(id, reques) == null;
    }

    public Boolean del (int id){
        return userMap.remove(id) != null;
    }

    public WebSocketSession get (int id){
        return userMap.get(id);
    }

    public Boolean addInRoom (int userid,WebSocketSession reques){
        return roomMap.put(userid, reques) == null;
    }

    public Boolean delInRoom (int userid){
        return roomMap.remove(userid) != null;
    }

    public WebSocketSession getInRoom (int userid){
        return roomMap.get(userid);
    }
}
