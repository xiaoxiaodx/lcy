package com.lcy.lt.response;

import lombok.Data;

import java.io.Serializable;

@Data
public class ResponseInfo<T> implements Serializable {

    /**
     * 状态码
     */
    protected int code;

    /**
     * 响应信息
     */
    protected String msg;

    /**
     * 返回数据
     */
    private T data;

    public static <T> ResponseInfo<T> success() {
        int code = ResponseCodeEnums.HTTP_STATUS_200.getCode();
        return new ResponseInfo<T>(code, ResponseCodeEnums.HTTP_STATUS_200.getMessage());
    }


    public static <T> ResponseInfo<T> success(T data) {
        int code = ResponseCodeEnums.HTTP_STATUS_200.getCode();
        return new ResponseInfo<T>(code, ResponseCodeEnums.HTTP_STATUS_200.getMessage(), data);
    }


    public static <T> ResponseInfo<T> fail(ResponseCodeEnums rescode) {
        int code = rescode.getCode();
        return new ResponseInfo<T>(code, rescode.getMessage());
    }

    public static <T> ResponseInfo<T> fail(ResponseCodeEnums rescode, T data) {
        int code = rescode.getCode();
        return new ResponseInfo<T>(code, rescode.getMessage(), data);
    }

    public static <T> ResponseInfo<T> fail(String msg) {
        int code = ResponseCodeEnums.HTTP_STATUS_500.getCode();
        return new ResponseInfo<T>(code, msg, null);
    }

    public static <T> ResponseInfo<T> fail(ResponseCodeEnums rescode, String msg, T data) {
        int code = rescode.getCode();
        return new ResponseInfo<T>(code, msg, data);
    }

    public static <T> ResponseInfo<T> fail(T data) {
        int code = ResponseCodeEnums.HTTP_STATUS_500.getCode();
        return new ResponseInfo<T>(code, ResponseCodeEnums.HTTP_STATUS_500.getMessage(), data);

    }

    public static <T> ResponseInfo<T> fail() {
        int code = ResponseCodeEnums.HTTP_STATUS_500.getCode();
        return new ResponseInfo<T>(code, ResponseCodeEnums.HTTP_STATUS_500.getMessage());

    }

    public ResponseInfo(ResponseCodeEnums statusEnums) {
        this.code = statusEnums.getCode();
        this.msg = statusEnums.getMessage();
    }

    public ResponseInfo() {


    }


    /**
     * 若没有数据返回，可以人为指定状态码和提示信息
     */
    public ResponseInfo(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public ResponseInfo(int code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

}