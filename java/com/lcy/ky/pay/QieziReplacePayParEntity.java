package com.lcy.ky.pay;

import lombok.Data;

import java.io.Serializable;

@Data
public class QieziReplacePayParEntity implements Serializable {


    String appId = "20551061";//商户号
    String appOrderNo;//订单号
    String orderAmt;//金额
    String payId = "401";
    String accName;//姓名
    String accNo;//出款账号
    String bankName;//银行名称
    String notifyURL="http://154.88.26.220:80/replacepay_res";//回调地址
    String sign;

}
