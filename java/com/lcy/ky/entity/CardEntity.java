package com.lcy.ky.entity;

import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;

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
@TableName("ky_card")
@ApiModel(value = "CardEntity对象", description = "")
public class CardEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @NonNull
    private Integer id;

    @ApiModelProperty("卡名称、类型")
    @TableField("name")
    @NonNull
    private String name;


    @ApiModelProperty("图片路径")
    @TableField("img_path")
    @NonNull
    private String imgPath;

    @TableField("price")
    @NonNull
    private BigDecimal price;

    @ApiModelProperty("一个周期的时间(天)")
    @TableField("cycle_time")
    private Integer cycleTime;

    @ApiModelProperty("总奖金")
    @TableField("total_reward")
    private BigDecimal totalReward;

    @ApiModelProperty("激活时间")
    @TableField("active_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime activeTime;

    @ApiModelProperty(value = "卡规则",hidden = true)
    @TableField(exist = false)
    @JsonIgnore
    private List<CardCycleRewardRuleEntity> rules;

    @ApiModelProperty("最大周期数量")
    @TableField("cycle_max_count")
    private Integer cycleMaxCount;

    @ApiModelProperty(value = "逻辑删除",hidden = true)
    @TableField("delete_flag")
    @TableLogic
    @JsonIgnore
    private Byte deleteFlag;
}
