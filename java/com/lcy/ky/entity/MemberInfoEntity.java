package com.lcy.ky.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.math.BigDecimal;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 会员定义
 * </p>
 *
 * @author dmj
 * @since 2024-01-11
 */
@Getter
@Setter
@TableName("ky_member_info")
@ApiModel(value = "MemberInfoEntity对象", description = "会员定义")
public class MemberInfoEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @ApiModelProperty("会员层级")
    @TableField("level")
    private String level;

    @ApiModelProperty("团队奖励")
    @TableField("team_reward")
    private BigDecimal teamReward;

    @ApiModelProperty("最低业绩")
    @TableField("min_achievement")
    private BigDecimal minAchievement;
}
