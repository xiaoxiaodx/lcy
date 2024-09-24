package com.lcy.lt.entity.http;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductStatistics implements Serializable {

    @ApiModelProperty("名称")
    String name;
    @ApiModelProperty("数量")
    String count;

    @ApiModelProperty("今日收益")
    String dailyIncome;

    @ApiModelProperty("累计收益")
    String totalIncome;

}
