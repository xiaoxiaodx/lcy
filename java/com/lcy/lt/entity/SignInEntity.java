package com.lcy.lt.entity;

import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;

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
 * @since 2024-01-11
 */
@Getter
@Setter
@TableName("lt_sign_in")
@ApiModel(value = "SignInEntity对象", description = "")
public class SignInEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @TableField("user_id")
    private Integer userId;

    @ApiModelProperty("签到奖励")
    @TableField("reward")
    private BigDecimal reward;

//    @ApiModelProperty("额外奖励")
//    @TableField("additional_reward")
//    private BigDecimal additionalReward;

    @ApiModelProperty(value = "逻辑删除", hidden = true)
    @TableField("delete_flag")
    @TableLogic
    @JsonIgnore
    private Byte deleteFlag;

    @ApiModelProperty("签到时间")
    @TableField("create_time")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDateTime createTime;

//    @ApiModelProperty("签到日期")
//    @TableField("sign_in_date")
//    @JsonFormat(pattern = "yyyy-MM-dd")
//    LocalDate signInDate;

}
