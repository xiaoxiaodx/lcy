package com.lcy.ky.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 *
 * </p>
 *
 * @author dmj
 * @since 2024-01-17
 */
@Getter
@Setter
@TableName("ky_user_jxb_balance_income")
@ApiModel(value = "UserJxbIncomeEntity对象", description = "")
public class UserJxbIncomeEntity implements Serializable {


    static final int Type_NULL = 0;//空
    public static final int Type_SignIn = 1;//签到收益
    public static final int Type_Promotion = 2;//推广收益
    public static final int Type_BalanceIncome = 3;//余额利息
    public static final int Type_Product = 4;//产品收益

    public static final int Type_Card = 4;//卡收益
    public static final int Type_InitialShare = 5;//原始股分红
    public static final int Type_JbjIncome = 6;//健保家收益


    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;


    @ApiModelProperty("当前用户id")
    @TableField("user_id")
    private Integer userId;


    @ApiModelProperty("当前前余额(未计算当前收益之前的余额)")
    @TableField("balance")
    private BigDecimal balance;

    @ApiModelProperty("当前收益")
    @TableField("income")
    private BigDecimal income;

    @ApiModelProperty("收益类型")
    @TableField("type")
    private Integer type;

    @ApiModelProperty("收益时间")
    @TableField("income_time")
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)        // 反序列化
    @JsonSerialize(using = LocalDateTimeSerializer.class)        // 序列化
    private LocalDateTime incomeTime;
}
