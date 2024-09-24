package com.lcy.lt.entity.http;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class TimeRange implements Serializable {

    @ApiModelProperty("起始时间")
    LocalDateTime startT;
    @ApiModelProperty("结束时间")
    LocalDateTime endT;
}
