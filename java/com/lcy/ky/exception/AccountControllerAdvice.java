package com.lcy.ky.exception;


import com.lcy.ky.response.ResponseCodeEnums;
import com.lcy.ky.response.ResponseInfo;

import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.MyBatisSystemException;
import org.springframework.jdbc.BadSqlGrammarException;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;


@RestControllerAdvice
@Slf4j
@ControllerAdvice(basePackages = "com.lcy.ky.controller")
public class AccountControllerAdvice {


    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseInfo exceptionHander(MethodArgumentNotValidException e) {
        log.warn("数据校验异常{},异常类型{}", e.getMessage(), e.getClass());

        String msg = "";

        BindingResult bindingResult = e.getBindingResult();
        Map<String, String> map = new HashMap<>();
        List<FieldError> errs = bindingResult.getFieldErrors();
        for(int i=0;i<errs.size();i++){
            FieldError item = errs.get(i);
            map.put(item.getField(), item.getDefaultMessage());
            msg = item.getDefaultMessage();
        }
        return ResponseInfo.fail(ResponseCodeEnums.HTTP_STATUS_400, msg, map);

    }

    @ExceptionHandler(BindException.class)
    public ResponseInfo exceptionHander(BindException e) {
        log.warn("数据校验异常{},异常类型{}", e.getMessage(), e.getClass());
        BindingResult bindingResult = e.getBindingResult();
        Map<String, String> map = new HashMap<>();

        String msg = "";
        List<FieldError> errs = bindingResult.getFieldErrors();
        for(int i=0;i<errs.size();i++){
            FieldError item = errs.get(i);
            map.put(item.getField(), item.getDefaultMessage());
            msg = item.getDefaultMessage();
        }


        return ResponseInfo.fail(ResponseCodeEnums.HTTP_STATUS_400, msg, map);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseInfo exceptionHander(ConstraintViolationException e) {
        log.warn("数据校验异常{},异常类型{}", e.getMessage(), e.getClass());
        Map<Object, String> map = new HashMap<>();


        String msg = "";
        for (ConstraintViolation<?> violation : e.getConstraintViolations()) {
            map.put(violation.getPropertyPath(), violation.getMessage());
            msg = violation.getMessage();
        }

        return ResponseInfo.fail(ResponseCodeEnums.HTTP_STATUS_400, msg, map);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseInfo exceptionHander(MissingServletRequestParameterException e) {
        log.warn("请求参数缺失", e.getMessage());
        Map<Object, String> map = new HashMap<>();
        map.put(e.getParameterName(), "不存在");

        return ResponseInfo.fail(ResponseCodeEnums.HTTP_STATUS_400, "参数校验失败", map);
    }

    @ExceptionHandler(Throwable.class)
    public ResponseInfo<String> exception(Throwable throwable) {
        log.error("\n=============================================================================================" +
                "\n========================================   其他异常   =========================================" +
                "\n==============================================================================================", throwable);
        return ResponseInfo.fail(ResponseCodeEnums.HTTP_STATUS_500);
    }

    @ExceptionHandler(BadSqlGrammarException.class)
    public ResponseInfo<String> exception(BadSqlGrammarException exception) {
        log.error("\n=============================================================================================" +
                "\n===================================   数据库异常-语法错误   ======================================" +
                "\n=============================================================================================", exception);
        return ResponseInfo.fail(ResponseCodeEnums.HTTP_STATUS_500);
    }

    @ExceptionHandler(MyBatisSystemException.class)
    public ResponseInfo<String> exception(MyBatisSystemException exception) {
        log.error("\n=============================================================================================" +
                "\n==================================   数据库异常-mybait错误   ===================================" +
                "\n=============================================================================================", exception);
        return ResponseInfo.fail(ResponseCodeEnums.HTTP_STATUS_500);
    }


}