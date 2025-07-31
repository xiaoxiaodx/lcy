package com.lcy.lt.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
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
 * @since 2024-11-11
 */
@Getter
@Setter
@TableName("bc_record")
@ApiModel(value = "RecordEntity对象", description = "")
public class RecordEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @ApiModelProperty("数字1")
    @TableField("n1")
    private Integer n1;

    @ApiModelProperty("数字2")
    @TableField("n2")
    private Integer n2;

    @ApiModelProperty("数字3")
    @TableField("n3")
    private Integer n3;

    @ApiModelProperty("求和")
    @TableField("sum")
    private Integer sum;

    @ApiModelProperty("期数")
    @TableField("idx")
    private Integer idx;

    @ApiModelProperty("大小")
    @TableField("big_or_small")
    private String bigOrSmall;

    @ApiModelProperty("单双")
    @TableField("single_or_double")
    private String singleOrDouble;

    @TableField("is_baozi")
    private Integer isBaozi;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("create_time")
    private LocalDateTime createTime;

    @ApiModelProperty("逻辑删除")
    @TableField("delete_flag")
    @TableLogic
    private Integer deleteFlag;
}
