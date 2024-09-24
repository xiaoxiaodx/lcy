package com.lcy.lt.entity;

import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 团队推广
 * </p>
 *
 * @author dmj
 * @since 2024-09-12
 */
@Getter
@Setter
@TableName("lt_transaction_records")
@ApiModel(value = "TransactionRecordsEntity对象", description = "团队推广")
public class TransactionRecordsEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value="id",type = IdType.AUTO)
    private Integer id;

    @ApiModelProperty("产生消费的用户")
    @TableField("user_id")
    private Integer userId;

    @ApiModelProperty("消费用户的名字")
    @TableField("user_name")
    private String userName;

    @ApiModelProperty("交易名目")
    @TableField("transaction_name")
    private String transactionName;

    @ApiModelProperty("交易金额")
    @TableField("transaction_money")
    private BigDecimal transactionMoney;


    @ApiModelProperty("交易状态（ 0:发起交易失败 1：交易中 2：交易成功 3：未支付 4交易失败 5交易超时）")
    @TableField("transaction_status")
    private Byte transactionStatus;

    @ApiModelProperty("产品单价")
    @TableField("product_unit_price")
    Integer productUnitPrice;

    @ApiModelProperty("购买的产品数量")
    @TableField("product_count")
    Integer productCount;


    @ApiModelProperty("内部订单")
    @TableField("appOrderNo")
    private String appOrderNo;

    @ApiModelProperty("第三方平台订单")
    @TableField("orderNo")
    private String orderNo;


    @ApiModelProperty("一级奖励用户id")
    @TableField("level1_user_id")
    private Integer level1UserId;

    @ApiModelProperty("一级奖励用户名字")
    @TableField("level1_user_name")
    private String level1UserName;

    @ApiModelProperty("一级奖励")
    @TableField("level1_income")
    private Integer level1Income;

    @ApiModelProperty("二级奖励用户id")
    @TableField("level2_user_id")
    private Integer level2UserId;

    @ApiModelProperty("二级奖励用户名字")
    @TableField("level2_user_name")
    private String level2UserName;

    @ApiModelProperty("二级奖励")
    @TableField("level2_income")
    private Integer level2Income;

    @ApiModelProperty("三级奖励用户id")
    @TableField("level3_user_id")
    private Integer level3UserId;

    @ApiModelProperty("三级奖励用户名字")
    @TableField("level3_user_name")
    private String level3UserName;

    @ApiModelProperty("三级奖励")
    @TableField("level3_income")
    private Integer level3Income;

    @TableField("remarks")
    private String remarks;

    @ApiModelProperty(value = "逻辑删除",hidden = true)
    @TableField("delete_flag")
    @TableLogic
    @JsonIgnore
    private Byte deleteFlag;
}
