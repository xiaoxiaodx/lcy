package com.lcy.lt.pay;

import lombok.Data;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.Serializable;

@Data
public class QieziReplaceCallback implements Serializable {

    String tradeNo;//系统订单号
    String outTradeNo;//商户订单号
    String mchId;   //本渠道系统分配的商户号
    Integer amount;
    String subject;
    Integer state;  //状态
    Long notifyTime;
    String sign;


}
