package com.lcy.ky.entity;

import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.lcy.ky.valid.ValidtorGroup;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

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
    @NotNull(message = "id不能为空",groups = ValidtorGroup.purchase.class)
    private Integer id;

    @ApiModelProperty("卡名称、类型")
    @TableField("name")
    @NotNull(message = "名字不能为空",groups = ValidtorGroup.purchase.class)
    private String name;


    @ApiModelProperty("图片路径")
    @TableField("img_path")
    private String imgPath;

    @TableField("price")
    @NotNull(message = "id不能为空",groups = ValidtorGroup.purchase.class)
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

    @ApiModelProperty(value = "卡规则", hidden = true)
    @TableField(exist = false)
    @JsonIgnore
    private List<CardCycleRewardRuleEntity> rules;

    @ApiModelProperty("最大周期数量")
    @TableField("cycle_max_count")
    private Integer cycleMaxCount;

    @ApiModelProperty("支付方式,微信(wx) 支付宝(zfb) 银行卡(yhk) 余额(ye)")
    @NotNull(message = "支付方式不能为空",groups = ValidtorGroup.purchase.class)
    @TableField(exist = false)
    private String payType;


    @ApiModelProperty(value = "逻辑删除", hidden = true)
    @TableField("delete_flag")
    @TableLogic
    @JsonIgnore
    private Byte deleteFlag;
}
