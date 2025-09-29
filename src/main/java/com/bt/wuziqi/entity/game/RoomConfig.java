package com.bt.wuziqi.entity.game;

import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Component
public class RoomConfig {
    private ConcurrentMap<String, Room> roomMap=new ConcurrentHashMap<>();// 通过房间id查询房间
    private ConcurrentMap<Integer,String> userInRoomMap =new ConcurrentHashMap<>();// 通过用户id查询房间id

    public void addRoom(Room room, int userId1, int userId2)
    {
    	roomMap.put(room.getRoomId(), room);
        userInRoomMap.put(userId1, room.getRoomId());
        userInRoomMap.put(userId2, room.getRoomId());
    }

    public void removeRoom(String roomId)
    {
        Room room = roomMap.get(roomId);
        roomMap.remove(roomId);
        userInRoomMap.remove(room.getUser1().getId());
        userInRoomMap.remove(room.getUser2().getId());
    }

    public Room getRoom(String roomId)
    {
        return roomMap.get(roomId);
    }

    public Room getRoomByUserId(int userId){

        return roomMap.get(userInRoomMap.get(userId));
    }
}
