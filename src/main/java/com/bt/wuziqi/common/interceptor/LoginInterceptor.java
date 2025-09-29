package com.bt.wuziqi.common.interceptor;

import com.bt.wuziqi.common.constant.Contstant;
import com.bt.wuziqi.common.until.JwtUntil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Slf4j
@Component
public class LoginInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String token = request.getHeader(Contstant.TOKEN_NAME);
        log.info("验证token");
        Boolean jwtTrue = JwtUntil.isJwtTrue(token);
        if(jwtTrue){
            return true;
        }
        log.error("token验证失败,token:{}", token);
        response.setStatus(401);
        return false;
    }
}
