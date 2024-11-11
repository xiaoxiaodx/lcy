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
 * 
 * </p>
 *
 * @author dmj
 * @since 2024-09-12
 */
@Getter
@Setter
@TableName("lt_fudai")
@ApiModel(value = "FudaiEntity对象", description = "")
public class FudaiEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    @ApiModelProperty("产品名称")
    @TableField("name")
    private String name;
    @ApiModelProperty("本金")
    @TableField("seed_money")
    private Integer seedMoney;

    @ApiModelProperty("起始奖励")
    @TableField("start_money")
    private Integer startMoney;

    @ApiModelProperty("邀约奖励")
    @TableField("invite_reward")
    private Integer inviteReward;

    @ApiModelProperty("限购数量")
    @TableField("purchase_limits")
    private Integer purchaseLimits;

    @ApiModelProperty("库存(总数-购买数量=库存)")
    @TableField("inventory")
    private Integer inventory;

    @ApiModelProperty("总数量")
    @TableField("total")
    private Integer total;

    @ApiModelProperty("基数（买一次减少的次数）")
    @TableField("base")
    private Integer base;
    @ApiModelProperty(value = "逻辑删除",hidden = true)
    @TableField("delete_flag")
    @TableLogic
    @JsonIgnore
    private Byte deleteFlag;
}
