package com.lcy.ky.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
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
 * @since 2024-01-16
 */
@Getter
@Setter
@TableName("ky_user_card_income")
@ApiModel(value = "UserCardIncomeEntity对象", description = "")
public class UserCardIncomeEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @TableField("user_card_id")
    private Integer userCardId;

    @TableField("card_id")
    private Integer cardId;

    @TableField("income_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")

    private LocalDateTime incomeTime;

    @TableField("income_cycle_index")
    private Integer incomeCycleIndex;

    @TableField("income")
    private BigDecimal income;
}
