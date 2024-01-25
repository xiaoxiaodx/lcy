package com.lcy.ky.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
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
@TableName("ky_user_share_income")
@ApiModel(value = "UserShareIncomeEntity对象", description = "")
public class UserShareIncomeEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @ApiModelProperty("用户原始股id")
    @TableField("user_share_id")
    private Integer userShareId;

    @TableField("income_time")
    private LocalDateTime incomeTime;

    @TableField("income")
    private BigDecimal income;
}
