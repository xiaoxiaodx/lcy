package com.lcy.lt.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 理财
 * </p>
 *
 * @author dmj
 * @since 2024-09-12
 */
@Getter
@Setter
@TableName("lt_licai")
@ApiModel(value = "LicaiEntity对象", description = "理财")
public class LicaiEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    @ApiModelProperty("产品名称")
    @TableField("name")
    private String name;
    @ApiModelProperty("本金")
    @TableField("seed_money")
    private Integer seedMoney;

    @ApiModelProperty("周期")
    @TableField("period")
    private Integer period;

    @ApiModelProperty("日收益")
    @TableField("daily_income")
    private Integer dailyIncome;

    @ApiModelProperty("到期返回")
    @TableField("fixed_interest")
    private Integer fixedInterest;

    @ApiModelProperty("限购数量")
    @TableField("purchase_limits")
    private Integer purchaseLimits;

    @ApiModelProperty(value = "逻辑删除",hidden = true)
    @TableField("delete_flag")
    @TableLogic
    @JsonIgnore
    private Byte deleteFlag;
}
