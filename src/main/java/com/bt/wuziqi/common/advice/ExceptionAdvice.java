package com.bt.wuziqi.common.advice;

import com.bt.wuziqi.entity.Response;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

@ResponseBody
@Slf4j
@ControllerAdvice
public class ExceptionAdvice {
    @ExceptionHandler(Exception.class)
    public Response<?> handleException(Exception e) {
        log.error("Exception:", e);
        return Response.error("服务器异常");
    }

}
