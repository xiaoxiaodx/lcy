package com.lcy.lt.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.math.BigDecimal;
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
 * @since 2024-10-16
 */
@Getter
@Setter
@TableName("lt_fund")
@ApiModel(value = "FundEntity对象", description = "")
public class FundEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @ApiModelProperty("名字")
    @TableField("name")
    private String name;

    @ApiModelProperty("定投名字")
    @TableField("investment_name")
    private String investmentName;


    @ApiModelProperty("定投价格")
    @TableField("investment_price")
    private Integer investmentPrice;

    @ApiModelProperty("定投日率")
    @TableField("investment_dailyrate")
    private BigDecimal investmentDailyrate;


    @ApiModelProperty("复投名字")
    @TableField("reinvestment_name")
    private String reinvestmentName;

    @ApiModelProperty("复投日率")
    @TableField("reinvestment_dailyrate")
    private BigDecimal reinvestmentDailyrate;

    @ApiModelProperty("最大购买数量")
    @TableField("max_purchase_count")
    private Integer maxPurchaseCount;

    @ApiModelProperty("逻辑删除")
    @TableField("delete_flag")
    @TableLogic
    private Byte deleteFlag;
}
