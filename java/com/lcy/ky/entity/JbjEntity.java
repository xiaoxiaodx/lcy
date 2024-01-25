package com.lcy.ky.entity;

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
 * 
 * </p>
 *
 * @author dmj
 * @since 2024-01-11
 */
@Getter
@Setter
@TableName("ky_jbj")
@ApiModel(value = "JbjEntity对象", description = "")
public class JbjEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @ApiModelProperty("周期，默认月")
    @TableField("time_unit")
    private String timeUnit;

    @ApiModelProperty("单位时间内缴费")
    @TableField("cycle_payment")
    private BigDecimal cyclePayment;

    @ApiModelProperty("连续缴费的最小次数,才能发放奖励")
    @TableField("lasts_payment_min_count")
    private Integer lastsPaymentMinCount;

    @ApiModelProperty("单位时间领取金额")
    @TableField("cycle_obtain")
    private BigDecimal cycleObtain;

    @ApiModelProperty("最大领取次数")
    @TableField("cycle_obtain_max_count")
    private Integer cycleObtainMaxCount;

    @ApiModelProperty(value = "逻辑删除",hidden = true)
    @TableField("delete_flag")
    @TableLogic
    @JsonIgnore
    private Byte deleteFlag;
}
