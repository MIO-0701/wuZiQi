package com.bt.wuziqi.entity.game;

import com.bt.wuziqi.entity.Response;
import com.bt.wuziqi.entity.response.UserResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.util.ArrayDeque;
import java.util.Queue;

@Slf4j
@Component
public class Matcher {
    private Queue<UserResponse> shortQueue = new ArrayDeque<>();
    private Queue<UserResponse> hightQueue = new ArrayDeque<>();
    private Queue<UserResponse> veryHightQueue = new ArrayDeque<>();
    ObjectMapper objectMapper = new ObjectMapper();
    @Autowired
    MatchMap matchMap;
    @Autowired
    private RoomConfig roomConfig;

    public void add(UserResponse userResponse) {
        if(userResponse.getScore()<3000){
            synchronized (shortQueue){
                shortQueue.offer(userResponse);
                if(shortQueue.size()>1){
                    shortQueue.notify();
                }

            }
        }else if(userResponse.getScore()<5000){
            synchronized (hightQueue){
                hightQueue.offer(userResponse);
                if(hightQueue.size()>1){
                    hightQueue.notify();
                }
            }
        }else{
            synchronized (veryHightQueue){
                veryHightQueue.offer(userResponse);
                if(veryHightQueue.size()>1){
                    veryHightQueue.notify();
                }
            }
        }
    }

    public void remove(UserResponse userResponse){
        if(userResponse.getScore()<3000){
            synchronized (shortQueue){
                shortQueue.remove(userResponse);
            }
        }else if(userResponse.getScore()<5000){
            synchronized (hightQueue){
                hightQueue.remove(userResponse);
            }
        }else{
            synchronized (veryHightQueue){
                veryHightQueue.remove(userResponse);
            }
        }
    }

    public Matcher(){
        Thread t1 = new Thread(()->{
            while(true){
                matchDo(shortQueue);
            }
        });
        t1.start();
        Thread t2 = new Thread(()->{
            while(true){
                matchDo(hightQueue);
            }
        });
        t2.start();
        Thread t3 = new Thread(()->{
            while(true){
                matchDo(veryHightQueue);
            }
        });
        t3.start();
    }

    public void matchDo(Queue<UserResponse>  queue){
        synchronized ( queue){
            try {
                if (queue.size() < 2) {
                    queue.wait();
                }
                UserResponse userResponse1 = queue.poll();
                UserResponse userResponse2 = queue.poll();
                if (userResponse1 == null){
                    return;
                }
                if (userResponse2 == null) {
                    queue.offer(userResponse1);
                    return;
                }
                WebSocketSession webSocketSession1 = matchMap.get(userResponse1.getId());
                WebSocketSession webSocketSession2 = matchMap.get(userResponse2.getId());
                if (webSocketSession1 == null) {
                    queue.offer(userResponse2);
                    return;
                }
                if (webSocketSession2 == null) {
                    queue.offer(userResponse1);
                    return;
                }
                if (webSocketSession1 == webSocketSession2) {
                    queue.offer(userResponse1);
                    return;
                }
                webSocketSession1.sendMessage(new TextMessage(objectMapper.writeValueAsString(Response.success(userResponse2))));
                webSocketSession2.sendMessage(new TextMessage(objectMapper.writeValueAsString(Response.success(userResponse1))));

                Room room = new Room();
                log.info("用户{}和用户{}进入对局", userResponse1.getUsername(), userResponse2.getUsername());
                roomConfig.addRoom(room, userResponse1.getId(), userResponse2.getId());

            } catch (Exception e) {
                log.error(e.getMessage());
            }

        }
    }
}
