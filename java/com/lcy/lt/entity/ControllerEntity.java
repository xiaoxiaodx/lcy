package com.lcy.lt.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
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
@TableName("bc_controller")
@ApiModel(value = "ControllerEntity对象", description = "")
public class ControllerEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @TableField("n1")
    private Integer n1;

    @TableField("n2")
    private Integer n2;

    @TableField("n3")
    private Integer n3;

    @ApiModelProperty("是否包子（0：否 1：是）")
    @TableField("is_baozi")
    private Integer isBaozi;

    @ApiModelProperty("大小")
    @TableField("big_or_small")
    private String bigOrSmall;

    @ApiModelProperty("单双")
    @TableField("single_or_double")
    private String singleOrDouble;

    @ApiModelProperty(value = "设置人id",hidden = true)
    @TableField("controller_id")
    private Integer controllerId;

    @ApiModelProperty(value = "设置人姓名",hidden = true)
    @TableField("controller_name")
    private String controllerName;

    @ApiModelProperty(value = "逻辑删除",hidden = true)
    @TableField("delete_flag")
    @TableLogic
    private Integer deleteFlag;
}
