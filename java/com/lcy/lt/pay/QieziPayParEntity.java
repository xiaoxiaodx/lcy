package com.lcy.lt.pay;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class QieziPayParEntity implements Serializable {

    Integer amount = 1000;//金额（分）
    String body = "1234";//商品描述
    String mchName = "longten";//商户号
    String outTradeNo = "" ;//订单号
    String upNotifyUrl = "https://lt.ltssgfjh.com/pay_res";//回调地址
    String wayCode = "yhk";//支付类型：1.支付宝，2.微信, 3银联
    String sign = "";


    @ApiModelProperty("签到时间")
    @TableField("create_time")
    private LocalDateTime createTime;
//
//
//    String appId = "20551061";//商户号
//    String appOrderNo;//订单号
//    String orderAmt;//金额
//    /*   支付类型
//    1113	银行卡代收回RMB
//    1114	银行卡代收回U/RMB
//    1130   微信H5
//    1131   支付宝H5*/
//    String payId = "";
//
//    String payName="";//姓名 付款人姓名，支付类型为1113、1114不能为空
//    String notifyURL="";//用户提交成功回调地址
//    String jumpURL="";//用户提交支付订单后跳转地址
//    /*按字典顺序排序，Md5加密32位大写，签名串示例：
//    appId=20081160
//    &appOrderNo=123132132124
//    &orderAmt=100.00
//    &payId=1114
//    &key=E5681D9605EA1688239482C27037AD96
//     */
//    String sign;
}
