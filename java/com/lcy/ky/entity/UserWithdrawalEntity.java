package com.lcy.ky.entity;

import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.lcy.ky.valid.ValidtorGroup;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Null;

/**
 * <p>
 * 
 * </p>
 *
 * @author dmj
 * @since 2024-01-23
 */
@Getter
@Setter
@TableName("ky_user_withdrawal")
@ApiModel(value = "UserWithdrawalEntity对象", description = "")
public class UserWithdrawalEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id",type = IdType.AUTO)
    private Integer id;

    @ApiModelProperty("用户id")
    @TableField("user_id")
    private Integer userId;

    @ApiModelProperty("银行卡号")
    @TableField("bank_card")
//    @NotBlank(message = "不能为空",groups = ValidtorGroup.insert.class)
    private String bankCard;

    @ApiModelProperty("提现金额")
    @TableField("money")
    @Min(value = 100,message = "必须大于等于100",groups = ValidtorGroup.insert.class)
    @NotNull(message = "不能为空",groups = ValidtorGroup.insert.class)
    private BigDecimal money;

    @ApiModelProperty("银行类型（中农工建）")
    @TableField("bank_type")
//    @NotBlank(message = "不能为空",groups = ValidtorGroup.insert.class)
    private String bankType;

    @ApiModelProperty(value = "提现状态",hidden = true)
    @TableField("status")
    private String status;

    @ApiModelProperty(value = "提现时间",hidden = true)
    @TableField("withdrawal_time")
    private LocalDateTime withdrawalTime;

    @ApiModelProperty(value = "逻辑删除",hidden = true)
    @TableField("delete_flag")
    @TableLogic
    private Byte deleteFlag;
}
