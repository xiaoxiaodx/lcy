package com.lcy.ky.rabbitmq;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserCostMsg implements Serializable {

    static final int Cost_Type_Defalut = 0;
    static final int Cost_Type_Product = 1;
    static final int Cost_Type_Share = 2;
    static final int Cost_Type_Card = 3;

    static final int Cost_Type_Jbj = 4;
    int type;
    String name;
    BigDecimal cost;
    int userId;
}
