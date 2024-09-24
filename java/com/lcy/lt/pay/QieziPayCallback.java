package com.lcy.lt.pay;

import lombok.Data;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.Serial;
import java.io.Serializable;

@Data
public class QieziPayCallback implements Serializable {

    String mchId;
    String tradeNo;   //渠道订单号，平台的
    Integer amount;
    String outTradeNo;//商户订单ID,自己的订单号
    String sign;
    String subject;
    Long notifyTime;
    Integer tradeStatus;
}
