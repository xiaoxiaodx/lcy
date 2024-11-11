package com.lcy.lt.entity;

import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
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
@TableName("lt_user_info")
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

    @TableField("addr")
    @ApiModelProperty("地址")
    private String addr;

    @TableField("team_salary")
    @ApiModelProperty("团长薪水")
    private Integer teamSalary;


    @TableField("team_salary_request_status")
    @ApiModelProperty("团长薪水申请状态 0申请失败，1:申请中 2申请成功")
    private Integer teamSalaryRequestStatus;

    @ApiModelProperty("邀请码")
    @TableField("invitation_code")
    private String invitationCode;

    @ApiModelProperty("签到收益")
    @TableField("sign_in_income")
    private Integer signInIncome;


//    @ApiModelProperty(value = "上一次签到时间",hidden = true)
//    @TableField("signin_pre_time")
//    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
//    private LocalDateTime signinPreTime;

    @ApiModelProperty(value = "连续签到天数")
    @TableField("signin_lasts_days")
    private Integer signinLastsDays;

    @ApiModelProperty("团队/产品收益")
    @TableField("team_product_income")
    private BigDecimal teamProductIncome;


    @ApiModelProperty("提现余额")
    @TableField("withdrawal_balance")
    private BigDecimal WithdrawalBalance;

    @ApiModelProperty("团队福袋激活数量")
    @TableField("invatetion_active_count")
    private Integer invatetionActiveCount;

    @ApiModelProperty("福袋数量")
    @TableField("fudai_count")
    private Integer fudaiCount;

    @ApiModelProperty("福袋累计金额")
    @TableField("fudai_income")
    private Integer fudaiIncome;

    @ApiModelProperty("福袋今日新增")
    @TableField("fudai_income_daily")
    private Integer fudaiIncomeDaily;


    @ApiModelProperty("理财数量")
    @TableField("lichai_count")
    private Integer lichaiCount;

    @ApiModelProperty("理财日收益")
    @TableField("lichai_income_daily")
    private Integer lichaiIncomeDaily;

    @ApiModelProperty("理财收益")
    @TableField("lichai_income")
    private Integer lichaiIncome;

    @ApiModelProperty("股份数量")
    @TableField("share_count")
    private Integer shareCount;


    @ApiModelProperty("股份日分红")
    @TableField("share_income_daily")
    private Integer shareIncomeDaily;
    @ApiModelProperty("股份分红")
    @TableField("share_income")
    private Integer shareIncome;


    @ApiModelProperty("定投数量")
    @TableField("fund_investment_count")
    private Integer fundInvestmentCount;
    @ApiModelProperty("定投日收益")
    @TableField("fund_investment_income_daily")
    private Integer fundInvestmentIncomeDaily;

    @ApiModelProperty("定投收益")
    @TableField("fund_investment_income")
    private Integer fundInvestmentIncome;

    @ApiModelProperty("复投数量")
    @TableField("fund_reinvestment_count")
    private Integer fundReinvestmentCount;
    @ApiModelProperty("复投日收益")
    @TableField("fund_reinvestment_income_daily")
    private Integer fundReinvestmentIncomeDaily;

    @ApiModelProperty("复投收益")
    @TableField("fund_reinvestment_income")
    private Integer fundReinvestmentIncome;


    @ApiModelProperty("基金余额")
    @TableField("fund_balance")
    private BigDecimal fundBalance;



    @ApiModelProperty("拉黑状态,0正常 1提现拉黑")
    @TableField("black_status")
    private Integer blackStatus;


    @TableField(exist = false)
    @ApiModelProperty(hidden = true)
    private String token;


    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("create_time")
    private LocalDateTime createTime;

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
