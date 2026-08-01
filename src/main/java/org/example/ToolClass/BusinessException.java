package org.example.ToolClass;

public class BusinessException extends RuntimeException{
    //处理业务异常
    public BusinessException(String message){
        super(message);
    }
}
