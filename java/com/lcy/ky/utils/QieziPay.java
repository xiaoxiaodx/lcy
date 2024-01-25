package com.lcy.ky.utils;


import com.lcy.ky.response.ResponseInfo;
import lombok.Data;
import org.apache.tomcat.util.security.MD5Encoder;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import org.springframework.web.client.RestTemplate;
import org.apache.commons.codec.digest.DigestUtils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.LinkedHashMap;


@Data
public class QieziPay {


    static String secret = "44bbf38844e3459b9867d1a3db190327";
    static String merchantNum = "baojia";

    static String payUrl = "http://qiezipay777.com/api/pay/api/unifiedorder";

//    static String payUrl = "http://127.0.0.1:9001";
    static RestTemplate restTemplate = new RestTemplate();

    static public void pay(
            Integer userid,
            String tamount,//金额（分）
            String twayCode/*支付类型：1.支付宝，2.微信, 3银联*/) {

        String mchName = merchantNum;//商户号
        String outTradeNo = "" + userid;//订单号
        String body = "1234";//商品描述
        String amount = tamount;//金额（分）
        String upNotifyUrl = "http://www.baidu.com&waycode=801";//回调地址
        String wayCode = twayCode;//支付类型：1.支付宝，2.微信, 3银联

        HttpHeaders headers = new HttpHeaders();
//        String str1 = "?amount=" + amount
//                + "&body=" + body
//                + "&mchName=" + mchName
//                + "&outTradeNo=" + outTradeNo
//                + "&upNotifyUrl=" + upNotifyUrl
//                + "&wayCode=" + wayCode
//                + "&secret=" + secret;
      //  string1="amount=1000&body=232&mchName=test&outTradeNo=12332223&upNotifyUrl=http://www.baidu.com&waycode=801&secret=87ad8f3d9d5748d397033fe980581166";
        String baseStr = "amount=" + amount
                + "&body=" + body
                + "&mchName=" + mchName
                + "&outTradeNo=" + outTradeNo
                + "&upNotifyUrl=" + upNotifyUrl
                + "&wayCode=" + wayCode;

        String string1 = baseStr + "&secret=" + secret;

        String sign = DigestUtils.md5Hex(string1).toUpperCase();

        String desUrl =  "?"+baseStr + "&sign="+sign;

        ResponseEntity response = restTemplate.exchange(payUrl+desUrl, HttpMethod.POST, new HttpEntity(null, headers), String.class);

        System.out.println(response.getBody());

    }
}
