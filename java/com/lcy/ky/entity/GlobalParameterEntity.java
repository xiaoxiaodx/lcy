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
@TableName("lt_global_parameter")
@ApiModel(value = "GlobalParameterEntity对象", description = "")
public class GlobalParameterEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

//    @ApiModelProperty("税率")
//    @TableField("withdrawal_tax_rate")
//    private BigDecimal WithdrawalTaxRate;
//
//    @ApiModelProperty("最小提现金额")
//    @TableField("withdrawal_min_money")
//    private BigDecimal jxbWithdrawalMinMoney;
//
//    @TableField("withdrawal_min_hour")
//    private Integer jxbWithdrawalMinHour;
//
//    @TableField("withdrawal_max_hour")
//    private Integer jxbWithdrawalMaxHour;
//
//    @ApiModelProperty("签到奖励")
//    @TableField("sign_in_reward")
//    private BigDecimal signInReward;
//

    @ApiModelProperty("下载路径")
    @TableField("download_url")
    private String downloadUrl;


    @ApiModelProperty(value = "逻辑删除",hidden = true)
    @TableField("delete_flag")
    @TableLogic
    @JsonIgnore
    private Byte deleteFlag;
}
