package com.lcy.lt.pay;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;



@Data
@AllArgsConstructor
@NoArgsConstructor
public class QieziPayResEntity implements Serializable {

    @ApiModelProperty("支付链接")
    String payUrl;

}
