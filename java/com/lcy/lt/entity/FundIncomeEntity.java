package com.lcy.lt.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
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
 * @since 2024-10-16
 */
@Getter
@Setter
@TableName("lt_fund_income")
@ApiModel(value = "FundIncomeEntity对象", description = "")
public class FundIncomeEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @ApiModelProperty("用户id")
    @TableField("user_id")
    private Integer userId;

    @ApiModelProperty("定投数量")
    @TableField("investment_count")
    private Integer investmentCount;

    @ApiModelProperty("定投金额")
    @TableField("investment_money")
    private Integer investmentMoney;

    @ApiModelProperty("定投日收益")
    @TableField("investment_dailyincome")
    private Integer investmentDailyincome;

    @ApiModelProperty("复投数量")
    @TableField("reinvestment_count")
    private Integer reinvestmentCount;

    @ApiModelProperty("复投金额")
    @TableField("reinvestment_money")
    private Integer reinvestmentMoney;

    @ApiModelProperty("复投日收益")
    @TableField("reinvestment_dailyincome")
    private Integer reinvestmentDailyincome;

    @TableField("status_txt")
    private String statusTxt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("create_time")
    private LocalDateTime createTime;

    @ApiModelProperty(value = "逻辑删除",hidden = true)
    @TableField("delete_flag")
    @TableLogic
    private Byte deleteFlag;
}
