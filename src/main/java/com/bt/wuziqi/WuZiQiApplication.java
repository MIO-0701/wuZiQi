package com.bt.wuziqi;

import com.bt.wuziqi.mapper.UserMapper;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.stereotype.Controller;

@SpringBootApplication
public class WuZiQiApplication {

    public static ConfigurableApplicationContext context;
    public static void main(String[] args) {
        context = SpringApplication.run(WuZiQiApplication.class, args);

    }

}
