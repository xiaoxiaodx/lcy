package com.lcy.ky.rabbitmq;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserCashIncomeMsg implements Serializable {

    static final int Cash_Income_Type_Defalut = 0;
    static final int Cash_Income_Type_Team = 1; //团队奖
    public static final int Cash_Income_Type_Realease = 2;//释放


    private int type;
    private BigDecimal cash;
    private int userId;

}
