package com.lcy.lt.pay;

import lombok.Data;

import java.io.Serializable;

@Data
public class QieziReplacePayEntity implements Serializable {

    Integer amount;//金额
    String clientIp="127.0.0.1";
    String dfAccount; //代付账号
    String dfAccountUser;//代付姓名
    String dfAccountTypeName;//银行
    String dfAccountChild;//支行名称

    String mchId = "866615499327963136";//商户号
    String notifyUrl = "http://Apps.ltssgfjh.com/replacepay_res";//回调地址

    String outTradeNo;//商户订单号
    String subject = "lt";//商品描述
    Long reqTime;

    String wayCode="zfb";//支付方式
    String sign;
}
