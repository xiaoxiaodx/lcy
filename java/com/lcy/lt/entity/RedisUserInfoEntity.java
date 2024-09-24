package com.lcy.lt.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Data
public class RedisUserInfoEntity implements Serializable {


    @ApiModelProperty("唯一id")
    private Integer id;

//    @ApiModelProperty("上级id")
//    private Integer parentId;

    private String username;

//    @ApiModelProperty("角色")
//    private String role;


    private String memberLevel;
//
//
    private BigDecimal teamAchievement;


    private String name;

    private String password;

    private String idCard;


    private String bankCardNumber;


    private String phone;

    private String token;

    private String role;

    private String invitationCode;

    private String shareCode;

//    @ApiModelProperty("原始股")
//    @TableField("initial_share")
//    private Long initialShare;
//
//    @ApiModelProperty("上市股")
//    @TableField("ipo")
//    private Long ipo;
//
//    @ApiModelProperty("jxb余额")
//    @TableField("jxb_balance")
//    private BigDecimal jxbBalance;
//
//    @ApiModelProperty("jxb余额收益日率")
//    @TableField("jxb_balance_incom_rate")
//    private BigDecimal jxbBalanceIncomRate;
//
//
//    @ApiModelProperty("jbj收益")
//    @TableField("jbj_income")
//    private BigDecimal jbjIncome;
//
//    @ApiModelProperty("卡收益")
//    @TableField("card_income")
//    private BigDecimal cardIncome;
//
//    @ApiModelProperty("产品收益")
//    @TableField("product_income")
//    private BigDecimal productIncome;
//
//    @ApiModelProperty("原始股收益")
//    @TableField("share_income")
//    private BigDecimal shareIncome;
//
//    @ApiModelProperty("签到收益")
//    @TableField("sign_in_income")
//    private BigDecimal signInIncome;
//
//
//    @ApiModelProperty("现金余额")
//    @TableField("cash_balance")
//    private BigDecimal cashBalance;
//
//
//    @ApiModelProperty("总签到次数")
//    @TableField("sign_in_count")
//    private Integer signInCount;
//
//    @ApiModelProperty(value = "上一次签到时间",hidden = true)
//    @TableField("signin_pre_time")
//    private LocalDateTime signinPreTime;
//
//    @ApiModelProperty(value = "连续签到天数",hidden = true)
//    @TableField("signin_lasts_days")
//    private Integer signinLastsDays;
//
//    @ApiModelProperty(value = "jbj上一次缴费时间",hidden = true)
//    @TableField("jbj_payment_pretime")
//    private LocalDateTime jbjPaymentPretime;
//
//    @ApiModelProperty(value = "jbj持续缴费次数",hidden = true)
//    @TableField("jbj_lasts_payment_count")
//    private Integer jbjLastsPaymentCount;
//
//    @ApiModelProperty(value = "jbj缴费次数",hidden = true)
//    @TableField("jbj_payment_count")
//    private Integer jbjPaymentCount;
//
//    @ApiModelProperty(value = "jbj上一次领取时间",hidden = true)
//    @TableField("jbj_obtain_pretime")
//    private LocalDateTime jbjObtainPretime;
//
//    @ApiModelProperty(value = "jbj领取次数",hidden = true)
//    @TableField("jbj_obtain_count")
//    private Integer jbjObtainCount;
//

    @ApiModelProperty(value = "逻辑删除",hidden = true)
    @TableField("delete_flag")
    @TableLogic
    @JsonIgnore
    private Byte deleteFlag;



}
