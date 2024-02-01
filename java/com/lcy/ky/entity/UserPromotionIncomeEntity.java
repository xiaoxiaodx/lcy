package com.lcy.ky.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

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
@TableName("ky_user_promotion_income")
@ApiModel(value = "UserPromotionIncomeEntity对象", description = "")
public class UserPromotionIncomeEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @ApiModelProperty("产生消费的用户")
    @TableField("cost_user_id")
    private Integer costUserId;

    @ApiModelProperty("消费用户的名字")
    @TableField("cost_user_name")
    private String costUserName;


//    static final int Cost_Type_Product = 1;
//    static final int Cost_Type_Share = 2;
//    static final int Cost_Type_Card = 3;
//    static final int Cost_Type_Jbj = 4;
    @ApiModelProperty("消费类型")
    @TableField("cost_type")
    private Integer costType;

    @ApiModelProperty("消费的东西的名字")
    @TableField("cost_name")
    private String costName;

    @ApiModelProperty("消费")
    @TableField("cost")
    private BigDecimal cost;

    @ApiModelProperty("产生收益的id")
    @TableField("income_user_id")
    private Integer incomeUserId;

    @ApiModelProperty("产生收益的用户名字")
    @TableField("income_user_name")
    private String incomeUserName;

    @ApiModelProperty("团队业绩")
    @TableField("user_team_achievement")
    private BigDecimal userTeamAchievement;

    @ApiModelProperty("团队管理奖")
    @TableField("achievenment_reward")
    private BigDecimal achievenmentReward;

    @ApiModelProperty("几级用户产生奖励")
    @TableField("promotion_level")
    private Integer promotionLevel;

    @ApiModelProperty("奖励的上市股")
    @TableField("ipo")
    private Integer ipo;

    @ApiModelProperty("推广奖励")
    @TableField("promotion_reward")
    private BigDecimal promotionReward;


    @ApiModelProperty("推广奖励")
    @TableField("create_time")
    private LocalDateTime createTime;

    @ApiModelProperty(value = "逻辑删除",hidden = true)
    @TableField("delete_flag")
    @TableLogic
    @JsonIgnore
    private Byte deleteFlag;



}
