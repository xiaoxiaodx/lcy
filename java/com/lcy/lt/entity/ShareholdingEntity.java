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
 * 股权
 * </p>
 *
 * @author dmj
 * @since 2024-09-12
 */
@Getter
@Setter
@TableName("lt_shareholding")
@ApiModel(value = "ShareholdingEntity对象", description = "股权")
public class ShareholdingEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value="id",type = IdType.AUTO)
    private Integer id;

    @ApiModelProperty("产品名称")
    @TableField("name")
    private String name;

    @ApiModelProperty("本金")
    @TableField("seed_money")
    private Integer seedMoney;

    @ApiModelProperty("周期,空为永久")
    @TableField("period")
    private Integer period;

    @ApiModelProperty("日收益")
    @TableField("weekly_income")
    private Integer weeklyIncome;

    @ApiModelProperty("原始股")
    @TableField("share")
    private Integer share;

    @ApiModelProperty("限购数量")
    @TableField("purchase_limits")
    private Integer purchaseLimits;

    @ApiModelProperty("总数量")
    @TableField("total")
    private Integer total;

    @ApiModelProperty("库存(总数-购买数量=库存)")
    @TableField("inventory")
    private Integer inventory;

    @ApiModelProperty(value = "逻辑删除",hidden = true)
    @TableField("delete_flag")
    @TableLogic
    @JsonIgnore
    private Byte deleteFlag;
}
