package com.lcy.ky.entity.http;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Data
@NoArgsConstructor

public class ProductStatistics implements Serializable {

    @ApiModelProperty("分类名称")
    String name;
    @ApiModelProperty("分类数量,带单位")
    String count;

    List<ProductStatistics> ProductStatistics;

    public ProductStatistics(String name, String count) {

        this.name = name;
        this.count = count;
    }
}
