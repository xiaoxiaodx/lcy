package com.lcy.ky.rabbitmq;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserInfoChange implements Serializable {


    Integer userId;

    String des; //描述
    //
    Integer changeCount;

    //
    Object changeMoney;

}
