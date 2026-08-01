package org.example.ToolClass;

import org.example.dto.Result;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

//处理全局异常
@RestControllerAdvice
public class GlobalException {
    //处理业务方面的
    @ExceptionHandler(BusinessException.class)
    public Result HandleBusinessException(BusinessException e){
        return Result.error(400,e.getMessage());
    }

    //处理全局异常
    @ExceptionHandler(Exception.class)
    public Result HandleBusinessException(Exception e){
        e.printStackTrace();
        return Result.error("服务器内部错误");
    }
}
