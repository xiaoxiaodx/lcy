package com.lcy.ky.entity.http;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class FundDetailsEntity implements Serializable {

    @ApiModelProperty("消费名目")
    String name;

    @ApiModelProperty("类型")
    String type;

    @ApiModelProperty("金额")
    BigDecimal money;

    @ApiModelProperty("时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    LocalDateTime time;

    @ApiModelProperty("状态")
    @JsonFormat(pattern = "1:支付中 2:支付完成 3:支付完成")
    Byte status;

}
