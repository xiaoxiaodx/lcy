package com.lcy.ky.response;

import lombok.Getter;

/**
 * 错误码和错误信息定义类
 * 1、错误码定义规则为 5为数字.
 * 2、前两位表示业务场景（哪个微服务），最后三位表示错误码。例如:100001。10:通用 001:系统未知
 * 异常
 * 3.维护错误码后需要维护错误描述，将他们定义为枚举形式
 * 错误码前2位列表:
 * 10: 通用
 * 11: 用户服务
 * 12: 定位服务
 * 13: 差分账号分配服务
 * <p>
 * 错误码前后位列表::
 **/
@Getter
public enum ResponseCodeEnums {

    HTTP_STATUS_200(200, "Ok"),
    HTTP_STATUS_400(400, "Invalid data"),
    HTTP_STATUS_401(401, "Unauthorized"),
    HTTP_STATUS_403(403, "Forbidden"),
    HTTP_STATUS_404(404, "Not Found"),
    HTTP_STATUS_500(500, "Internal Server Error");

    private final int code;

    private final String message;

    ResponseCodeEnums(int responseCode, String message) {
        this.code = responseCode;
        this.message = message;
    }

}

