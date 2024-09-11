package com.lcy.ky.entity;

import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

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
@TableName("ky_user_info")
@ApiModel(value = "UserInfoEntity对象", description = "")
public class UserInfoEntity implements Serializable,UserDetails {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @ApiModelProperty("上级")
    @TableField("parent_id")
    private Integer parentId;

    @TableField("username")
    private String username;

    @TableField("password")
    private String password;


    @TableField("pay_password")
    private String payPassword;


    @ApiModelProperty("角色")
    @TableField("role")
    private String role;

    @ApiModelProperty("会员名称")
    @TableField("member_level")
    private String memberLevel;

    @ApiModelProperty("团队业绩")
    @TableField("team_achievement")
    private BigDecimal teamAchievement;

    @TableField("name")
    @ApiModelProperty("姓名")
    private String name;

    @TableField("id_card")
    @ApiModelProperty("身份证")
    private String idCard;

    @TableField("bank_card_number")
    @ApiModelProperty("银行卡号")
    private String bankCardNumber;

    @TableField("bank_name")
    @ApiModelProperty("银行名")
    private String bankName;

    @TableField("bank_addr")
    @ApiModelProperty("银行开户地")
    private String bankAddr;

    @TableField("phone")
    @ApiModelProperty("手机号")
    private String phone;

    @TableField("phone1")
    @ApiModelProperty("手机号1")
    private String phone1;

    @ApiModelProperty("邀请码")
    @TableField("invitation_code")
    private String invitationCode;

    @ApiModelProperty("原始股")
    @TableField("initial_share")
    private Long initialShare;

    @ApiModelProperty("上市股")
    @TableField("ipo")
    private Long ipo;

    @ApiModelProperty("jxb余额")
    @TableField("jxb_balance")
    private BigDecimal jxbBalance;


    @ApiModelProperty("jbj收益")
    @TableField("jbj_income")
    private BigDecimal jbjIncome;

    @ApiModelProperty("jbj下一个收益时间")
    @TableField("jbj_next_income_time")
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)		// 反序列化
    @JsonSerialize(using = LocalDateTimeSerializer.class)		// 序列化
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime jbjNextIncomeTime;

    @ApiModelProperty("卡收益")
    @TableField("card_income")
    private BigDecimal cardIncome;

    @ApiModelProperty("产品收益")
    @TableField("product_income")
    private BigDecimal productIncome;

    @ApiModelProperty("原始股收益")
    @TableField("share_income")
    private BigDecimal shareIncome;

    @ApiModelProperty("签到收益")
    @TableField("sign_in_income")
    private BigDecimal signInIncome;


    @ApiModelProperty("现金余额")
    @TableField("cash_balance")
    private BigDecimal cashBalance;


    @ApiModelProperty("总签到次数")
    @TableField("sign_in_count")
    private Integer signInCount;

    @ApiModelProperty("拉黑状态,0正常 1提现拉黑")
    @TableField("black_status")
    private Integer blackStatus;


    @ApiModelProperty(value = "上一次签到时间",hidden = true)
    @TableField("signin_pre_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime signinPreTime;

    @ApiModelProperty(value = "连续签到天数",hidden = true)
    @TableField("signin_lasts_days")
    private Integer signinLastsDays;




    @TableField(exist = false)
    @ApiModelProperty(hidden = true)
    private String token;

    @ApiModelProperty(value = "产品列表",hidden = true)
    @TableField(exist = false)
    private List<UserProductEntity> productList;

    @ApiModelProperty(value = "原始股列表",hidden = true)
    @TableField(exist = false)
    private List<UserShareEntity> shareList;

    @ApiModelProperty(value = "卡列表",hidden = true)
    @TableField(exist = false)
    private List<UserCardEntity> cardList;

    @ApiModelProperty(value = "逻辑删除",hidden = true)
    @TableField("delete_flag")
    @TableLogic
    @JsonIgnore
    private Byte deleteFlag;

    @ApiModelProperty(value = "角色列表",hidden = true)
    @TableField(exist = false)
    private List<RoleEntity> roles;

    @Override
    @ApiModelProperty(hidden = true)
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return roles;
    }

    @Override
    @ApiModelProperty(hidden = true)
    public boolean isAccountNonExpired() {
        return true;
    }//账号没有过期？

    @Override
    @ApiModelProperty(hidden = true)
    public boolean isAccountNonLocked() {
        return true;
    }//账号没有锁住？

    @Override
    @ApiModelProperty(hidden = true)
    public boolean isCredentialsNonExpired() {
        return true;
    }//密码没有过期？

    @Override
    @ApiModelProperty(hidden = true)
    public boolean isEnabled() {
        return true;
    }//账号能用？
}
