package com.lcy.lt.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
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
 * @since 2024-09-18
 */
@Getter
@Setter
@TableName("lt_share_income")
@ApiModel(value = "ShareIncomeEntity对象", description = "")
public class ShareIncomeEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @TableField(value = "user_id")
    private Integer userId;

    @ApiModelProperty("周收益")
    @TableField("weekly_income")
    private Integer weeklyIncome;

    @ApiModelProperty("产品数量")
    @TableField("prodcut_count")
    private Integer prodcutCount;

    @ApiModelProperty("股权数量")
    @TableField("share_count")
    private Integer shareCount;

    @ApiModelProperty("本金")
    @TableField("seek_money")
    private Integer seekMoney;


    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("create_time")
    private LocalDateTime createTime;

    @ApiModelProperty(value = "逻辑删除",hidden = true)
    @TableField("delete_flag")
    @TableLogic
    @JsonIgnore
    private Byte deleteFlag;
}
