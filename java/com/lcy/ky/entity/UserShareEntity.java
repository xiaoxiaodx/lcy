package com.lcy.ky.entity;

import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 股份售卖
 * </p>
 *
 * @author dmj
 * @since 2024-01-11
 */
@Getter
@Setter
@TableName("ky_user_share")
@ApiModel(value = "UserShareEntity", description = "股份售卖")
public class UserShareEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @ApiModelProperty("购买人")
    @TableField("user_id")
    private Integer userId;

    @ApiModelProperty("股份id")
    @TableField("share_id")
    private Integer shareId;

    @TableField("purchase_time")
    @ApiModelProperty(value = "购买时间",hidden = true)
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)		// 反序列化
    @JsonSerialize(using = LocalDateTimeSerializer.class)		// 序列化
    private LocalDateTime purchaseTime;

    @ApiModelProperty(value = "购买状态--- 1:购买中 2:已支付 3:购买完成",hidden = true)
    @TableField("purchase_status")
    byte purchaseStatus;

    @ApiModelProperty(value = "原始股",hidden = true)
    @TableField(exist = false)
    private ShareEntity shareEntity;

    @ApiModelProperty(value = "购买价格",hidden = true)
    @TableField(exist = false)
    private BigDecimal price;



    @ApiModelProperty(value = "东西名称",hidden = true)
    @TableField(exist = false)
    private String name;


    @ApiModelProperty(value = "上一次收益时间",hidden = true)
    @TableField("pre_income_time")
    private LocalDateTime preIncomeTime;

    @ApiModelProperty(value = "逻辑删除",hidden = true)
    @TableField("delete_flag")
    @TableLogic
    @JsonIgnore
    private Byte deleteFlag;
}
