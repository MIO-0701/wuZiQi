package com.bt.wuziqi.common.config;

import com.bt.wuziqi.common.interceptor.LoginInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

@Configuration
public class webConfig implements WebMvcConfigurer {
    @Autowired
    LoginInterceptor loginInterceptor;

    List<String> excludePaths=List.of("/user/login","/user/register","/**.html",
            "/**.css","/**.js","/**.png","/**.jpg","/**.jpeg","/css/**","/js/**","/assets/**","/game","/match");

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
            registry.addInterceptor(loginInterceptor)
                    .addPathPatterns("/**")
                    .excludePathPatterns(excludePaths);
    }
}
