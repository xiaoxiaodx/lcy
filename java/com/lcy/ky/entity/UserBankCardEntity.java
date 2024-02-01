package com.lcy.ky.entity;

import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.lcy.ky.valid.ValidtorGroup;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Null;

/**
 * <p>
 * 用户银行卡
 * </p>
 *
 * @author dmj
 * @since 2024-01-23
 */
@Getter
@Setter
@TableName("ky_user_bank_card")
@ApiModel(value = "UserBankCardEntity对象", description = "用户银行卡")
public class UserBankCardEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id",type = IdType.AUTO)
    private Integer id;

    @ApiModelProperty("号码")
    @TableField("number")
    @NotBlank(message = "卡号不能为空", groups = ValidtorGroup.insert.class)
    private String number;

    @ApiModelProperty("用户id")
    @TableField("user_id")
    private Integer userId;

    @ApiModelProperty("姓名")
    @TableField("name")
    @NotBlank(message = "姓名不能为空", groups = ValidtorGroup.insert.class)
    private String name;

    @ApiModelProperty("身份证")
    @TableField("id_card")
    @NotBlank(message = "身份证不能为空", groups = ValidtorGroup.insert.class)
    private String idCard;

    @ApiModelProperty("开户地")
    @TableField("addr")
    @NotBlank(message = "开户地不能为空", groups = ValidtorGroup.insert.class)
    private String addr;


    @ApiModelProperty("预留手机号")
    @TableField("phone")
    @NotBlank(message = "预留手机号不能为空", groups = ValidtorGroup.insert.class)
    private String phone;

    @ApiModelProperty("哪个银行(中农工建)")
    @TableField("type")
    @NotBlank(message = "银行不能为空", groups = ValidtorGroup.insert.class)
    private String type;

    @ApiModelProperty("支付密码")
    @TableField("pay_password")
    @NotBlank(message = "支付密码不能为空", groups = ValidtorGroup.insert.class)
    private String payPassword;


    @ApiModelProperty(value = "逻辑删除",hidden = true)
    @TableField("delete_flag")
    @TableLogic
    @JsonIgnore
    private Byte deleteFlag;
}
