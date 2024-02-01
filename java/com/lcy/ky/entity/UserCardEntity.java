package com.lcy.ky.entity;

import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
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

/**
 * <p>
 * 产品：卡
 * </p>
 *
 * @author dmj
 * @since 2024-01-11
 */
@Getter
@Setter
@TableName("ky_user_card")
@ApiModel(value = "UserCardEntity对象", description = "产品：卡")
public class UserCardEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @ApiModelProperty("购买用户")
    @TableField("user_id")
    private Integer userId;

    @TableField("card_id")
    private Integer cardId;

    @TableField(exist = false)
    @ApiModelProperty(hidden = false)
    private BigDecimal price;


    @TableField("purchase_time")
    @ApiModelProperty(value = "购买时间",hidden = true)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)		// 反序列化
    @JsonSerialize(using = LocalDateTimeSerializer.class)		// 序列化
    private LocalDateTime purchaseTime;

    @ApiModelProperty(value = "购买状态--- 1:购买中 2:已支付 3:购买完成",hidden = true)
    @TableField("purchase_status")
    byte purchaseStatus;


    @ApiModelProperty(value = "东西名称",hidden = true)
    @TableField(exist = false)
    private String name;

    @ApiModelProperty(value = "上一次收益时间",hidden = true)
    @TableField("pre_income_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)		// 反序列化
    @JsonSerialize(using = LocalDateTimeSerializer.class)		// 序列化
    private LocalDateTime preIncomeTime;

    @ApiModelProperty(value = "卡",hidden = true)
    @TableField(exist = false)
    private CardEntity cardEntity;


    @ApiModelProperty(value = "逻辑删除",hidden = true)
    @TableField("delete_flag")
    @TableLogic
    @JsonIgnore
    private Byte deleteFlag;
}
