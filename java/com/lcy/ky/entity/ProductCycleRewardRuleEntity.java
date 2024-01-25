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
@TableName("ky_product_cycle_reward_rule")
@ApiModel(value = "ProductCycleRewardRuleEntity对象", description = "")
public class ProductCycleRewardRuleEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @ApiModelProperty("归属卡id")
    @TableField("product_id")
    private Integer productId;

    @ApiModelProperty("周期索引,代表第几个周期,为0代表最终的周期")
    @TableField("cycle_index")
    private Integer cycleIndex;

    @ApiModelProperty("日率")
    @TableField("daily_income")
    private BigDecimal dailyIncome;

    @ApiModelProperty(value = "逻辑删除",hidden = true)
    @TableField("delete_flag")
    @TableLogic
    @JsonIgnore
    private Byte deleteFlag;
}
