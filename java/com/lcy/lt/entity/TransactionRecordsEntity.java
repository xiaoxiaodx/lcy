package com.lcy.lt.entity;

import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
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

    @TableId(value = "id", type = IdType.AUTO)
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
    private BigDecimal level1Income;

    @ApiModelProperty("二级奖励用户id")
    @TableField("level2_user_id")
    private Integer level2UserId;

    @ApiModelProperty("二级奖励用户名字")
    @TableField("level2_user_name")
    private String level2UserName;

    @ApiModelProperty("二级奖励")
    @TableField("level2_income")
    private BigDecimal level2Income;

    @ApiModelProperty("三级奖励用户id")
    @TableField("level3_user_id")
    private Integer level3UserId;

    @ApiModelProperty("三级奖励用户名字")
    @TableField("level3_user_name")
    private String level3UserName;

    @ApiModelProperty("三级奖励")
    @TableField("level3_income")
    private BigDecimal level3Income;

    @ApiModelProperty("1级团队名称")
    @TableField("team1_name")
    private String team1Name;

    @ApiModelProperty("1级团队用户id")
    @TableField("team1_user_id")
    private Integer team1UsrId;

    @ApiModelProperty("1级团队用户名")
    @TableField("team1_user_name")
    private String team1UsrName;


    @ApiModelProperty("1级团队收益")
    @TableField("team1_income")
    private BigDecimal team1Income;


    @ApiModelProperty("2级团队名称")
    @TableField("team2_name")
    private String team2Name;

    @ApiModelProperty("2级团队奖励用户id")
    @TableField("team2_user_id")
    private Integer team2UsrId;


    @ApiModelProperty("2级团队用户名")
    @TableField("team2_user_name")
    private String team2UsrName;


    @ApiModelProperty("2级团队收益")
    @TableField("team2_income")
    private BigDecimal team2Income;


    @ApiModelProperty("3级团队名称")
    @TableField("team3_name")
    private String team3Name;

    @ApiModelProperty("3级团队奖励用户id")
    @TableField("team3_user_id")
    private Integer team3UsrId;

    @ApiModelProperty("3级团队用户名")
    @TableField("team3_user_name")
    private String team3UsrName;


    @ApiModelProperty("3级团队收益")
    @TableField("team3_income")
    private BigDecimal team3Income;


    @ApiModelProperty("4级团队名称")
    @TableField("team4_name")
    private String team4Name;

    @ApiModelProperty("4级团队奖励用户id")
    @TableField("team4_user_id")
    private Integer team4UsrId;

    @ApiModelProperty("4级团队用户名")
    @TableField("team4_user_name")
    private String team4UsrName;


    @ApiModelProperty("4级团队收益")
    @TableField("team4_income")
    private BigDecimal team4Income;


    @TableField("remarks")
    private String remarks;


    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("create_time")
    private LocalDateTime createTime;

    @ApiModelProperty(value = "逻辑删除", hidden = true)
    @TableField("delete_flag")
    @TableLogic
    @JsonIgnore
    private Byte deleteFlag;
}
