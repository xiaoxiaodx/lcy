package com.lcy.ky.entity;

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
 * @since 2024-01-17
 */
@Getter
@Setter
@TableName("ky_global_parameter")
@ApiModel(value = "GlobalParameterEntity对象", description = "")
public class GlobalParameterEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @ApiModelProperty("日收益")
    @TableField("jxb_daily_rate")
    private BigDecimal jxbDailyRate;

    @ApiModelProperty("jxb余额释放率")
    @TableField("jxb_release_rate")
    private BigDecimal jxbReleaseRate;

    @ApiModelProperty("税率")
    @TableField("jxb_withdrawal_tax_rate")
    private BigDecimal jxbWithdrawalTaxRate;

    @ApiModelProperty("最小提现金额")
    @TableField("jxb_withdrawal_min_money")
    private BigDecimal jxbWithdrawalMinMoney;

    @TableField("jxb_withdrawal_min_hour")
    private Integer jxbWithdrawalMinHour;

    @TableField("jxb_withdrawal_max_hour")
    private Integer jxbWithdrawalMaxHour;

    @ApiModelProperty("签到额外周期(天)")
    @TableField("sign_in_additional_cycle")
    private Integer signInAdditionalCycle;

    @ApiModelProperty("签到最小奖励")
    @TableField("sign_in_daily_min_reward")
    private BigDecimal signInDailyMinReward;

    @ApiModelProperty("签到最大奖励")
    @TableField("sign_in_daily_max_reward")
    private BigDecimal signInDailyMaxReward;

    @ApiModelProperty("签到周期额外奖励")
    @TableField("sign_in_cycle_additional_reward")
    private BigDecimal signInCycleAdditionalReward;

    @ApiModelProperty("下载路径")
    @TableField("download_url")
    private String downloadUrl;


    @ApiModelProperty(value = "逻辑删除",hidden = true)
    @TableField("delete_flag")
    @TableLogic
    @JsonIgnore
    private Byte deleteFlag;
}
