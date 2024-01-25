package com.lcy.ky.entity;

import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;

/**
 * <p>
 * xny
 * </p>
 *
 * @author dmj
 * @since 2024-01-11
 */
@Getter
@Setter
@TableName("ky_product")
@ApiModel(value = "ProductEntity对象", description = "xny")
public class ProductEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @NonNull
    private Integer id;

    @ApiModelProperty("1:新能源(到期返本) 2:村网(一直有奖励)")
    @TableField("type")
    @NonNull
    private Integer type;

    @ApiModelProperty("类型中文名")
    @TableField("type_nameZh")
    @NonNull
    private String typeNamezh;

    @ApiModelProperty("产品名")
    @TableField("name")
    @NonNull
    private String name;

    @ApiModelProperty("价格")
    @TableField("price")
    @NonNull
    private BigDecimal price;

    @ApiModelProperty("开发状态")
    @TableField("openness_status")
    private Byte opennessStatus;


    @ApiModelProperty("日利率")
    @TableField("daily_rate")
    private BigDecimal dailyRate;


    @ApiModelProperty("固定收益周期（每多少天一次收益）")
    @TableField("cycle")
    private Integer cycle;

    @ApiModelProperty("返本周期,一直收益的为空")
    @TableField("return_cycle")
    private Integer returnCycle;

    @ApiModelProperty(value = "收益规则",hidden = true)
    @TableField(exist = false)
    @JsonIgnore
    private List<ProductCycleRewardRuleEntity> rules;

    @ApiModelProperty(value = "逻辑删除",hidden = true)
    @TableField("delete_flag")
    @TableLogic
    @JsonIgnore
    private Byte deleteFlag;
}
