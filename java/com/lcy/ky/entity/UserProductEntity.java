package com.lcy.ky.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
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
 *
 * </p>
 *
 * @author dmj
 * @since 2024-01-15
 */
@Getter
@Setter
@TableName("ky_user_product")
@ApiModel(value = "UserProductEntity对象", description = "")
public class UserProductEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @ApiModelProperty("用户id")
    @TableField("user_id")
    private Integer userId;

    @ApiModelProperty("产品id")
    @TableField("product_id")
    private Integer productId;

    @ApiModelProperty("购买时间")
    @TableField("purchase_time")
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)        // 反序列化
    @JsonSerialize(using = LocalDateTimeSerializer.class)        // 序列化
    private LocalDateTime purchaseTime;

    @ApiModelProperty(value = "购买价格", hidden = true)
    @TableField(exist = false)
    private BigDecimal price;

    @ApiModelProperty(value = "东西名称", hidden = true)
    @TableField(exist = false)
    private String name;

    @ApiModelProperty(value = "购买状态--- 1:购买中 2:已支付 3:购买完成", hidden = true)
    @TableField("purchase_status")
    byte purchaseStatus;

    @ApiModelProperty(value = "上一次收益时间", hidden = true)
    @TableField("pre_income_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)        // 反序列化
    @JsonSerialize(using = LocalDateTimeSerializer.class)        // 序列化
    private LocalDateTime preIncomeTime;

    @ApiModelProperty(value = "产品",hidden = true)
    @TableField(exist = false)
    ProductEntity product;

}
