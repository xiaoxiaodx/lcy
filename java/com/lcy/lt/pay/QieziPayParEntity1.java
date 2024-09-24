package com.lcy.lt.pay;

import lombok.Data;

import java.io.Serializable;

@Data
public class QieziPayParEntity1  implements Serializable {

    Integer amount = 1000;//金额（分）
    String clientIp = "127.0.0.1";

    String mchId = "866461397929754624";
    String notifyUrl = "http://Apps.ltssgfjh.com/pay_res";//回调地址

//    String notifyUrl = "http://38.180.75.72:9100/pay_res";//回调地址
    String outTradeNo = "" ;//订单号

    Long reqTime;//商品描述
    String subject = "";//"商品描述"
    String wayCode = "yhk";//支付类型：1.支付宝，2.微信, 3银联
    String sign = "";
//    String mchName = "longten";//商户号

}
