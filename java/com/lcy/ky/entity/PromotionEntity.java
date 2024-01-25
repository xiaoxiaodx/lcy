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
 * 推广奖励设置	
 * </p>
 *
 * @author dmj
 * @since 2024-01-11
 */
@Getter
@Setter
@TableName("ky_promotion")
@ApiModel(value = "PromotionEntity对象", description = "推广奖励设置	")
public class PromotionEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @TableField("level")
    private Integer level;

    @ApiModelProperty("收益")
    @TableField("income_reward")
    private BigDecimal incomeReward;

    @ApiModelProperty("上市股份数量")
    @TableField("ipo_reward")
    private Integer ipoReward;
}
