package com.lcy.ky.entity;

import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.lcy.ky.valid.ValidtorGroup;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * <p>
 * 产品:股份	
 * </p>
 *
 * @author dmj
 * @since 2024-01-11
 */
@Getter
@Setter
@TableName("ky_share")
@ApiModel(value = "ShareEntity对象", description = "产品:股份	")
public class ShareEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @NotNull(message = "id不能为空",groups={ValidtorGroup.insert.class,ValidtorGroup.purchase.class})
    private Integer id;

    @TableField("price")
    @NotNull(message = "价格不能为空",groups={ValidtorGroup.insert.class,ValidtorGroup.purchase.class})
    private BigDecimal price;

    @ApiModelProperty("原始股数量")
    @TableField("initial_share_count")
    @NotNull(message = "原始股数量不能为空",groups={ValidtorGroup.insert.class,ValidtorGroup.purchase.class})
    private Integer initialShareCount;

    @ApiModelProperty("上市股份数量")
    @TableField("ipo_count")
    @NotNull(message = "上市股数量不能为空",groups={ValidtorGroup.insert.class,ValidtorGroup.purchase.class})
    private Integer ipoCount;

    @ApiModelProperty("日分红")
    @TableField("daily_dividends")
    @NotNull(message = "日分红不能为空",groups={ValidtorGroup.insert.class})
    private BigDecimal dailyDividends;

    @ApiModelProperty("支付方式,微信(wx) 支付宝(zfb) 银行卡(yhk) 余额(ye)")
    @NotBlank(message = "支付方式不能为空")
    @TableField(exist = false)
    private String payType;

    @ApiModelProperty(value = "逻辑删除",hidden = true)
    @TableField("delete_flag")
    @TableLogic
    @JsonIgnore
    private Byte deleteFlag;
}
