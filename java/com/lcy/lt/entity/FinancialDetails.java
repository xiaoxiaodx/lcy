package com.lcy.lt.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FinancialDetails implements Serializable {

    @ApiModelProperty("左上显示")
    String leftTop;


    @ApiModelProperty("左上显示")
    String leftBottom;

    @ApiModelProperty("中上显示")
    String midTop;

    @ApiModelProperty("中下显示")
    String midBottom;

    @ApiModelProperty("右上显示")
    String rightTop;

    @ApiModelProperty("右下上显示")
    String rightBottom;


    @ApiModelProperty(value = "时间", hidden = true)
    @JsonIgnore
    LocalDateTime time;

}
