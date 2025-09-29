package com.bt.wuziqi.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.util.Date;

@Data
public class UserInfo {
    @TableId(type = IdType.AUTO)
    private int id;
    private String username;
    private String password;
    private int score;
    private int totalCount;
    private int winCount;
    private int deleteFlag;
    private Date createTime;
    private Date updateTime;
}
