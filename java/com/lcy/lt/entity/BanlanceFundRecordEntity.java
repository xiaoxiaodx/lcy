package com.lcy.lt.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.math.BigDecimal;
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
@TableName("lt_banlance_fund_record")
@ApiModel(value = "BanlanceFundRecordEntity对象", description = "")
public class BanlanceFundRecordEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @TableField("user_id")
    private Integer userId;

    @ApiModelProperty("0：基金转余额  1：余额转基金")
    @TableField("type")
    private Byte type;

    @ApiModelProperty("记录金额")
    @TableField("money")
    private BigDecimal money;

    @ApiModelProperty("记录前的余额")
    @TableField("pre_withdrawal_balance")
    private BigDecimal preWithdrawalBalance;

    @ApiModelProperty("记录之前的基金")
    @TableField("pre_fund_balance")
    private BigDecimal preFundBalance;

    @ApiModelProperty("逻辑删除")
    @TableField("delete_flag")
    @TableLogic
    private Byte deleteFlag;
}
