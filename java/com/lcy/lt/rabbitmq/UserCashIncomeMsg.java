//package com.lcy.lt.rabbitmq;
//
//import lombok.AllArgsConstructor;
//import lombok.Data;
//import lombok.NoArgsConstructor;
//
//import java.io.Serializable;
//import java.math.BigDecimal;
//
//@Data
//@AllArgsConstructor
//@NoArgsConstructor
//public class UserCashIncomeMsg implements Serializable {
//
//    public static final int Cash_Income_Type_Defalut = 0;
//    public static final int Cash_Income_Type_Team = 1; //团队奖
//    public static final int Cash_Income_Type_Realease = 2;//释放
//
//    public static final int Cash_Income_Type_Recharge = 3;//充值
//    public static final int Cash_Income_Type_Withdrawal_Fail_Timeout = 4;//提现超时或者失败返回
//    private int type;
//    private BigDecimal cash;
//    private int userId;
//
//}
