package com.lcy.ky.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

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
 * 
 * </p>
 *
 * @author dmj
 * @since 2024-01-30
 */
@Getter
@Setter
@TableName("ky_user_qiezi_pay")
@ApiModel(value = "UserQieziPayEntity对象", description = "")
public class UserQieziPayEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;


    @TableField(value = "user_id")
    private Integer userId;
    @ApiModelProperty("手机号/账号")
    @TableField("phone")
    private String phone;

    @ApiModelProperty("姓名")
    @TableField("name")
    private String name;

    @TableField("money")
    private BigDecimal money;

    @ApiModelProperty(value = "用户订单号",hidden = true)
    @TableField("appOrderNo")
    @JsonIgnore
    private String appOrderNo;

    @ApiModelProperty(value = "平台订单号",hidden = true)
    @TableField("orderNo")
    @JsonIgnore
    private String orderNo;

    @ApiModelProperty(value = "1代表充值 2代表提现 3代表购买产品",hidden = true)
    @TableField("transaction_type")
    @JsonIgnore
    private Integer transactionType;


    @ApiModelProperty(value = "微信(wx) 支付宝(zfb) 银行卡(yhk) 云闪付(ysf) 数字人民币(szrmb)",hidden = true)
    @TableField("pay_type")
    @JsonIgnore
    private String payType;

    @ApiModelProperty(value = "0：失败 1：成功 2：正在处理 3：处理超时,4:处理失败")
    @TableField("status")
    private Integer status;

    @ApiModelProperty(value = "购买的产品类型：0无,1产品，2原始股，3卡，4健宝家")
    @TableField("purchase_product_type")
    Integer purchaseProductType;

    @ApiModelProperty(value = "购买的产品id")
    @TableField("purchase_product_id")
    Integer purchaseProductId;

    @ApiModelProperty(value = "购买的产品名称")
    @TableField("purchase_product_name")
    String purchaseProductName;

    @ApiModelProperty("备注信息")
    @TableField("remark")
    private String remark;

    @ApiModelProperty("交易时间")
    @TableField("create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)		// 反序列化
    @JsonSerialize(using = LocalDateTimeSerializer.class)		// 序列化
    private LocalDateTime createTime;

    @ApiModelProperty(value = "逻辑删除",hidden = true)
    @TableField("delete_flag")
    @TableLogic
    @JsonIgnore
    private Byte deleteFlag;
}
