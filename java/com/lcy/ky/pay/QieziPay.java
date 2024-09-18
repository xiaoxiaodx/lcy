package com.lcy.ky.pay;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.lcy.ky.entity.TransactionRecordsEntity;
import com.lcy.ky.entity.log.Qiezi;
import com.lcy.ky.redis.RedisPayExpire;
import com.lcy.ky.redis.redisson.MyRedissonLock;
import com.lcy.ky.response.ResponseInfo;
import com.lcy.ky.service.TransactionRecordsService;
import com.lcy.ky.service.UserInfoService;
import com.lcy.ky.utils.TimeZoneUtil;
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
import java.text.DecimalFormat;
import java.time.format.DateTimeFormatter;


@Data
@Service
public class QieziPay {

    Logger logger = LoggerFactory.getLogger(Qiezi.class);

    //static String payUrl = "http://eggplantpay.cn/newbankPay/crtOrder.do";//
    static String payUrl = "http://qiezipay777.com/api/pay/api/unifiedorder";

    static String replacePayUrl = "http://eggplantpay.cn/newbankPay/crtAgencyOrder.do";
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
    public ResponseInfo<QieziPayResEntity> pay(TransactionRecordsEntity te,String twayCode) {


        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        String tn = "lt_pay_" + TimeZoneUtil.now().format(formatter) + "_" + te.getUserId();
        HttpHeaders headers = new HttpHeaders();
        QieziPayParEntity qieziPayParEntity = new QieziPayParEntity();
        qieziPayParEntity.setOutTradeNo(tn);
        qieziPayParEntity.setAmount((int) (te.getTransactionMoney().doubleValue() * 100));//元转分  *100
        qieziPayParEntity.setWayCode(twayCode);

        String baseStr = "amount=" + qieziPayParEntity.getAmount()
                + "&body=" + qieziPayParEntity.getBody()
                + "&mchName=" + qieziPayParEntity.getMchName()
                + "&outTradeNo=" + qieziPayParEntity.getOutTradeNo()
                + "&upNotifyUrl=" + qieziPayParEntity.getUpNotifyUrl()
                + "&wayCode=" + qieziPayParEntity.getWayCode();

        String string1 = baseStr + "&secret=44bbf38844e3459b9867d1a3db190327";

        String sign = DigestUtils.md5Hex(string1).toUpperCase();

        qieziPayParEntity.setSign(sign);

        ResponseEntity response = restTemplate.exchange(payUrl, HttpMethod.POST, new HttpEntity(qieziPayParEntity, headers), String.class);

        // {"tradeNo":"20240129153352661dy6","mchName":"baojia","outTradeNo":"ky_pay_20240129153352_2","amount":10000,"payUrl":"https://www.xiaobai2031.com/p2/350382024012950555557","tradeStatus":"WAIT","msg":"下单成功"}}

        String requestpar = "发起支付 支付订单号:" + tn + "  金额:" + qieziPayParEntity.getAmount() + "回调地址:" + qieziPayParEntity.getUpNotifyUrl() + "  返回:" + response.getBody();

        logger.info(requestpar);

        String res = response.getBody().toString();

        JSONObject json = JSON.parseObject(res);


        String msg = "";
        te.setAppOrderNo(tn);
        if (json.getInteger("code") == 200) {

            JSONObject dataJson = json.getJSONObject("data");
            if (dataJson.containsKey("payUrl")) {

                if(dataJson.containsKey("tradeNo")) {
                    te.setOrderNo(json.getString("tradeNo"));
                }
                te.setTransactionStatus((byte) 1);
                te.setRemarks("正在支付");

                transactionRecordsService.save(te);
                redisPayExpire.setPayExpire(te.getId());

                //正在支付时要减去现金余额
//                userInfoService.updateWithdrawal(te.getUserId(),-te.getTranactionMoney());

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

    public boolean replacePay(String userid, String name, String banknumber, String bankname, String phone, Double money) {

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        String tn = "ky_" + TimeZoneUtil.now().format(formatter) + "_" + userid;
        HttpHeaders headers = new HttpHeaders();


        DecimalFormat df = new DecimalFormat("#0.00");
        String moneystr = df.format(money);


        QieziReplacePayParEntity rp = new QieziReplacePayParEntity();
        rp.setAppOrderNo(tn);
        rp.setBankName(bankname);
        rp.setAccNo(banknumber);
        rp.setAccName(name);
        rp.setOrderAmt(moneystr);
        //accName=jishu&accNo=621788888&appId=20476395&appOrderNo=20476395-20211224b&bankName=建设&orderAmt=20.00&payId=401&key=51BE5FA9394B040BFCF43D56ACA61ABE
        //accName=jishu&accNo=621788888&appId=20476395&appOrderNo=20476395-20211224b&bankName=建设&orderAmt=20.00&payId=401&key=51BE5FA9394B040BFCF43D56ACA61ABE
        String baseStr = "accName=" + rp.getAccName()
                + "&accNo=" + rp.getAccNo()
                + "&appId=" + rp.getAppId()
                + "&appOrderNo=" + rp.getAppOrderNo()
                + "&bankName=" + rp.getBankName()
                + "&orderAmt=" + rp.getOrderAmt()
                + "&payId=" + rp.getPayId();

        String string1 = baseStr + "&key=E1858AD5D63071AC014CEA69E5BD5F02";
        String sign = DigestUtils.md5Hex(string1).toUpperCase();


        rp.setSign(sign);
        //  封装参数，千万不要替换为Map与HashMap，否则参数无法传递
        MultiValueMap<String, String> params = new LinkedMultiValueMap<String, String>();
//  也支持中文
        params.add("accName", rp.getAccName());
        params.add("accNo", rp.getAccNo());
        params.add("appId", rp.getAppId());
        params.add("appOrderNo", rp.getAppOrderNo());
        params.add("bankName", rp.getBankName());
        params.add("orderAmt", rp.getOrderAmt());
        params.add("payId", rp.getPayId());
        params.add("notifyURL", rp.getNotifyURL());
        params.add("sign", rp.getSign());


        HttpEntity<MultiValueMap<String, String>> requestEntity = new HttpEntity<MultiValueMap<String, String>>(params, headers);


        ResponseEntity<String> response = restTemplate.exchange(replacePayUrl, HttpMethod.POST, requestEntity, String.class);


        String requestpar = "发起代付---> 订单:" + rp.getAppOrderNo() + "  签名:" + rp.getSign() + "  金额:" + rp.getOrderAmt() + "  回调地址:" + rp.getNotifyURL() + " 返回:" + response.getBody();


        logger.info("发起代付---> 原始串:" + string1);
        logger.info(requestpar);

        String res = response.getBody();

        TransactionRecordsEntity te = new TransactionRecordsEntity();
        te.setAppOrderNo(rp.getAppOrderNo());
        te.setTransactionMoney(BigDecimal.valueOf(money));
        te.setUserId(Integer.valueOf(userid));
        te.setUserName(name);
        te.setTransactionName("提现");
        JSONObject json = JSON.parseObject(res);
        if (json.getString("code").compareTo("0000") == 0) {
            te.setRemarks("提现中");
            te.setTransactionStatus((byte) 1);
            transactionRecordsService.save(te);


            return true;
        } else {
            te.setRemarks("提现发起失败");
            te.setTransactionStatus((byte) 0);
            transactionRecordsService.save(te);
            return false;
        }
    }


}
