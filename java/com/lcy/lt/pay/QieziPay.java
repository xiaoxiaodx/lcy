package com.lcy.lt.pay;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.lcy.lt.entity.TransactionRecordsEntity;
import com.lcy.lt.entity.log.Qiezi;
import com.lcy.lt.redis.RedisPayExpire;
import com.lcy.lt.redis.redisson.MyRedissonLock;
import com.lcy.lt.response.ResponseInfo;
import com.lcy.lt.service.TransactionRecordsService;
import com.lcy.lt.service.UserInfoService;
import com.lcy.lt.utils.TimeZoneUtil;
import lombok.Data;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;

import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.apache.commons.codec.digest.DigestUtils;

import java.math.BigDecimal;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.DecimalFormat;
import java.time.format.DateTimeFormatter;
import java.util.*;


@Data
@Service
public class QieziPay {

    Logger logger = LoggerFactory.getLogger(Qiezi.class);

    //static String payUrl = "http://eggplantpay.cn/newbankPay/crtOrder.do";//
    static String payUrl = "http://haiyang.mxdsf789.xyz/fczfl/api/pay/unifiedorder ";

    static String replacePayUrl = "http://www.qiezidf.xyz/fczfl/api/pay/unifiedorder";
    //            static String payUrl = "http://127.0.0.1:9001";
    static RestTemplate restTemplate = new RestTemplate();

    @Autowired
    RabbitTemplate rabbitTemplate;

    @Autowired
    TransactionRecordsService transactionRecordsService;

    @Autowired
    MyRedissonLock redissonLock;

    @Autowired
    RedisPayExpire redisPayExpire;

    @Autowired
    UserInfoService userInfoService;
//    public ResponseInfo<QieziPayResEntity> pay(
//            Integer userid,
//            String name,
//            String phone,
//            Integer tamount,//金额（元）
//            String twayCode,
//            Integer transactionType,
//            Integer purchaseProductType,//购买产品直接支付才有的2个参数
//            Integer purchaseProductId,
//            Integer userProductId,
//            String purchaseProductName) {
//
//
//        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
//        String tn = "lt_pay_" + TimeZoneUtil.now().format(formatter) + "_" + userid;
//        HttpHeaders headers = new HttpHeaders();
//        QieziPayParEntity qieziPayParEntity = new QieziPayParEntity();
//        qieziPayParEntity.setOutTradeNo(tn);
//        qieziPayParEntity.setAmount(tamount * 100);//元转分  *100
//        qieziPayParEntity.setWayCode(twayCode);
//
//        String baseStr = "amount=" + qieziPayParEntity.getAmount()
//                + "&body=" + qieziPayParEntity.getBody()
//                + "&mchName=" + qieziPayParEntity.getMchName()
//                + "&outTradeNo=" + qieziPayParEntity.getOutTradeNo()
//                + "&upNotifyUrl=" + qieziPayParEntity.getUpNotifyUrl()
//                + "&wayCode=" + qieziPayParEntity.getWayCode();
//
//        String string1 = baseStr + "&secret=44bbf38844e3459b9867d1a3db190327";
//
//        String sign = DigestUtils.md5Hex(string1).toUpperCase();
//
//        qieziPayParEntity.setSign(sign);
//
//        ResponseEntity response = restTemplate.exchange(payUrl, HttpMethod.POST, new HttpEntity(qieziPayParEntity, headers), String.class);
//
//        // {"tradeNo":"20240129153352661dy6","mchName":"baojia","outTradeNo":"ky_pay_20240129153352_2","amount":10000,"payUrl":"https://www.xiaobai2031.com/p2/350382024012950555557","tradeStatus":"WAIT","msg":"下单成功"}}
//
//        String requestpar = "发起支付 支付订单号:" + tn + "  金额:" + qieziPayParEntity.getAmount() + "回调地址:" + qieziPayParEntity.getUpNotifyUrl() + "  返回:" + response.getBody();
//
//        logger.info(requestpar);
//
//        String res = response.getBody().toString();
//
//        JSONObject json = JSON.parseObject(res);
//
//
////        UserQieziPayEntity userQieziPayEntity = new UserQieziPayEntity();
////        userQieziPayEntity.setUserId(userid);
////        userQieziPayEntity.setAppOrderNo(qieziPayParEntity.getOutTradeNo());
////        userQieziPayEntity.setMoney(BigDecimal.valueOf(tamount));
////        userQieziPayEntity.setPhone(phone);
////        userQieziPayEntity.setName(name);
////        userQieziPayEntity.setTransactionType(transactionType);
////        userQieziPayEntity.setPurchaseProductType(purchaseProductType);
////        userQieziPayEntity.setPurchaseProductId(purchaseProductId);
////        userQieziPayEntity.setPurchaseProductName(purchaseProductName);
////        userQieziPayEntity.setUserProductId(userProductId);
////        userQieziPayEntity.setCreateTime(TimeZoneUtil.now());
//
//        String msg = "";
//        if (json.getInteger("code") == 200) {
//
//            JSONObject dataJson = json.getJSONObject("data");
//            if (dataJson.containsKey("payUrl")) {
//
//                if(dataJson.containsKey("tradeNo")) {
//                    userQieziPayEntity.setOrderNo(json.getString("tradeNo"));
//                }
//                userQieziPayEntity.setStatus((byte) 1);
//                userQieziPayEntity.setRemark("正在支付");
//
//                userQieziPayService.save(userQieziPayEntity);
//
//                redisPayExpire.setPayExpire(userQieziPayEntity.getId());
//                return ResponseInfo.success(new QieziPayResEntity(dataJson.getString("payUrl")));
//            }
//
//        } else {
//            msg = json.getString("msg");
//        }
//
//
//        userQieziPayEntity.setTransactionType(1);
//        userQieziPayEntity.setStatus((byte) 0);
//        if (transactionType == UserQieziPayEntity.TransactionType_Recharge)
//            userQieziPayEntity.setRemark("发起充值失败");
//        else if (transactionType == UserQieziPayEntity.TransactionType_Withdrawl)
//            userQieziPayEntity.setRemark("发起提现失败");
//        else if (transactionType == UserQieziPayEntity.TransactionType_Product)
//            userQieziPayEntity.setRemark("发起购买产品失败");
//        userQieziPayService.save(userQieziPayEntity);
//
//        return ResponseInfo.fail(msg);
//    }

    /**
     * 1、做发起支付业务
     * 2、保存支付记录
     * 3、如果发起支付成功，则设置支付订单失效时间
     * */
//    public ResponseInfo<QieziPayResEntity> pay(TransactionRecordsEntity te,String twayCode) {
//
//
//        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
//        String tn = "lt_pay_" + TimeZoneUtil.now().format(formatter) + "_" + te.getUserId();
//        HttpHeaders headers = new HttpHeaders();
//        QieziPayParEntity qieziPayParEntity = new QieziPayParEntity();
//        qieziPayParEntity.setOutTradeNo(tn);
//        qieziPayParEntity.setAmount((int) (te.getTransactionMoney().doubleValue() * 100));//元转分  *100
//        qieziPayParEntity.setWayCode(twayCode);
//
//        String baseStr = "amount=" + qieziPayParEntity.getAmount()
//                + "&body=" + qieziPayParEntity.getBody()
//                + "&mchName=" + qieziPayParEntity.getMchName()
//                + "&outTradeNo=" + qieziPayParEntity.getOutTradeNo()
//                + "&upNotifyUrl=" + qieziPayParEntity.getUpNotifyUrl()
//                + "&wayCode=" + qieziPayParEntity.getWayCode();
//
//        String string1 = baseStr + "&secret=44bbf38844e3459b9867d1a3db190327";
//
//        String sign = DigestUtils.md5Hex(string1).toUpperCase();
//
//        qieziPayParEntity.setSign(sign);
//
//        ResponseEntity response = restTemplate.exchange(payUrl, HttpMethod.POST, new HttpEntity(qieziPayParEntity, headers), String.class);
//
//        // {"tradeNo":"20240129153352661dy6","mchName":"baojia","outTradeNo":"ky_pay_20240129153352_2","amount":10000,"payUrl":"https://www.xiaobai2031.com/p2/350382024012950555557","tradeStatus":"WAIT","msg":"下单成功"}}
//
//        String requestpar = "发起支付 支付订单号:" + tn + "  金额:" + qieziPayParEntity.getAmount() + "回调地址:" + qieziPayParEntity.getUpNotifyUrl() + "  返回:" + response.getBody();
//
//        logger.info(requestpar);
//
//        String res = response.getBody().toString();
//
//        JSONObject json = JSON.parseObject(res);
//
//
//        String msg = "";
//        te.setAppOrderNo(tn);
//        if (json.getInteger("code") == 200) {
//
//            JSONObject dataJson = json.getJSONObject("data");
//            if (dataJson.containsKey("payUrl")) {
//
//                if(dataJson.containsKey("tradeNo")) {
//                    te.setOrderNo(json.getString("tradeNo"));
//                }
//                te.setTransactionStatus((byte) 1);
//                te.setRemarks("正在支付");
//
//                transactionRecordsService.save(te);
//                redisPayExpire.setPayExpire(te.getId());
//
//                //正在支付时要减去现金余额
////                userInfoService.updateWithdrawal(te.getUserId(),-te.getTranactionMoney());
//
//                return ResponseInfo.success(new QieziPayResEntity(dataJson.getString("payUrl")));
//            }
//
//        } else {
//            msg = json.getString("msg");
//        }
//
//
//        te.setTransactionStatus((byte) 0);
//        te.setRemarks("发起交易失败");
//        transactionRecordsService.save(te);
//
//        return ResponseInfo.fail(msg);
//    }

    /**
     * 1、做发起支付业务
     * 2、保存支付记录
     * 3、如果发起支付成功，则设置支付订单失效时间
     */
    public ResponseInfo<QieziPayResEntity> pay(TransactionRecordsEntity te, String twayCode) {


        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        String tn = "lt_pay_" + TimeZoneUtil.now().format(formatter) + "_" + te.getUserId();
        HttpHeaders headers = new HttpHeaders();
        QieziPayParEntity1 pe = new QieziPayParEntity1();
        pe.setOutTradeNo(tn);
        pe.setAmount((int) (te.getTransactionMoney().doubleValue() * 100));//元转分  *100
        pe.setWayCode(twayCode);
        pe.setSubject(te.getTransactionName());
        Long utctime = System.currentTimeMillis();
        pe.setReqTime(utctime);

        Map<String, Object> signMap = new HashMap<>();
        signMap.put("amount", pe.getAmount());
        signMap.put("clientIp", pe.getClientIp());
        signMap.put("mchId", pe.getMchId());
        signMap.put("notifyUrl", pe.getNotifyUrl());
        signMap.put("outTradeNo", pe.getOutTradeNo());
        signMap.put("reqTime", pe.getReqTime());
        signMap.put("subject", pe.getSubject());
        signMap.put("wayCode", pe.getWayCode());

        pe.setSign(getSign(signMap, "7de81589336eafd6206caffb04e0252c3d56e996"));
        ResponseEntity response = restTemplate.exchange(payUrl, HttpMethod.POST, new HttpEntity(pe, headers), String.class);

        String requestpar = "发起支付 支付订单号:" + tn + "  金额:" + pe.getAmount() + "回调地址:" + pe.getNotifyUrl() + "  返回:" + response.getBody();

        logger.info(requestpar);

        String res = response.getBody().toString();

        JSONObject json = JSON.parseObject(res);


        String msg = "";
        te.setAppOrderNo(tn);
        if (json.getInteger("code") == 0) {

            JSONObject dataJson = json.getJSONObject("data");
            if (dataJson.containsKey("payUrl")) {

                if (dataJson.containsKey("tradeNo")) {
                    te.setOrderNo(json.getString("tradeNo"));
                }

                te.setTransactionStatus((byte) 1);
                te.setRemarks("正在支付");

                transactionRecordsService.save(te);
//                redisPayExpire.setPayExpire(te.getId());

                return ResponseInfo.success(new QieziPayResEntity(dataJson.getString("payUrl")));
            }
        } else {
            msg = json.getString("msg");
        }


        te.setTransactionStatus((byte) 0);
        te.setRemarks("发起交易失败");
        transactionRecordsService.save(te);

        return ResponseInfo.fail(msg);
    }

    public boolean replacePay(String userid, String name,
                              String banknumber,//银行卡号
                              String addr,//支行地址
                              String bankname, String phone, double money) {

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        String tn = "lt_" + TimeZoneUtil.now().format(formatter) + "_" + userid;


        QieziReplacePayEntity rp = new QieziReplacePayEntity();
        rp.setOutTradeNo(tn);
        rp.setDfAccountUser(name);
        rp.setDfAccountTypeName(bankname);
        rp.setDfAccountChild(addr);
        rp.setAmount((int) (money*100));
        rp.setDfAccount(banknumber);
        rp.setReqTime(System.currentTimeMillis());

        Map<String, Object> signMap = new HashMap<>();
        signMap.put("amount", rp.getAmount());
        signMap.put("clientIp", rp.getClientIp());
        signMap.put("dfAccount", rp.getDfAccount());
        signMap.put("dfAccountChild", rp.getDfAccountChild());
        signMap.put("dfAccountTypeName", rp.getDfAccountTypeName());
        signMap.put("dfAccountUser", rp.getDfAccountUser());
        signMap.put("mchId", rp.getMchId());
        signMap.put("notifyUrl", rp.getNotifyUrl());
        signMap.put("outTradeNo", rp.getOutTradeNo());
        signMap.put("reqTime", rp.getReqTime());
        signMap.put("subject", rp.getSubject());
        signMap.put("wayCode", rp.getWayCode());

        rp.setSign(getSign(signMap, "466a6c3edc48bb94e744dad99031766b5c1aac86"));

        HttpHeaders headers = new HttpHeaders();
        ResponseEntity<String> response = restTemplate.exchange(replacePayUrl, HttpMethod.POST, new HttpEntity(rp, headers), String.class);

        String requestpar = "发起代付---> 订单:" + rp.getOutTradeNo() + "  签名:" + rp.getSign() + "  金额:" + rp.getAmount() + "  回调地址:" + rp.getNotifyUrl() + " 返回:" + response.getBody();

        logger.info(requestpar);
        String res = response.getBody();
        TransactionRecordsEntity te = new TransactionRecordsEntity();
        te.setAppOrderNo(rp.getOutTradeNo());
        te.setTransactionMoney(BigDecimal.valueOf(money));
        te.setUserId(Integer.valueOf(userid));
        te.setUserName(name);
        te.setTransactionName("提现");
        JSONObject json = JSON.parseObject(res);
        if (json.getString("code").compareTo("0") == 0) {
            te.setRemarks("提现中");
            te.setTransactionStatus((byte) 1);
            transactionRecordsService.save(te);
//            redisPayExpire.setPayExpire(te.getId());
            return true;
        } else {
            te.setRemarks("提现发起失败");
            te.setTransactionStatus((byte) 0);
            transactionRecordsService.save(te);
            return false;
        }

    }

    public static String getSign(Map<String, Object> map, String skey) {
        if (map == null) {
            return "";
        }
        List<String> keyList = new ArrayList<>(map.keySet());
        Collections.sort(keyList);
        StringBuffer sb = new StringBuffer();
        for (int i = 0; i < keyList.size(); i++) {
            String key = keyList.get(i);
            Object value = map.get(key);
            sb.append(key + "=" + value + "&");
        }
        String signStr = sb.substring(0, sb.length() - 1);
        signStr = signStr + "&key=" + skey;
//        System.out.println("signStr:"+signStr);
        String md5Str = DigestUtils.md5Hex(signStr);
//        System.out.println(md5Str.toLowerCase());
        return md5Str.toLowerCase();
    }

//    签名窜:amount=38000&clientIp=127.0.0.1&mchId=866461397929754624&notifyUrl=http://175.11.90.234:9100/pay_res&outTradeNo=lt_pay_20240920134028_1&reqTime=1726810828925&subject=1234567899&wayCode=szrmb&key=7de81589336eafd6206caffb04e0252c3d56e996
//    e46f448e2dcb0728ca9d88e59d5a3b35
//
//
//    签名窜：amount=38000&clientIp=127.0.0.1&mchId=866461397929754624&notifyUrl=http://175.11.90.234:9100/pay_res&outTradeNo=lt_pay_20240920094246_1&reqTime=1726796566283&subject=盛世福袋&wayCode=wx&key=7de81589336eafd6206caffb04e0252c3d56e996
//    结果：fd47f9043d6a835df69fa330c8f66c02

}
