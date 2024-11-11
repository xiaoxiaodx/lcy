package com.lcy.lt.entity;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public class SalaryApplicationEntity implements Serializable {



    @ApiModelProperty("身份证")
    String idcard;

    @ApiModelProperty("姓名")
    String name;

    @ApiModelProperty("证件类型")
    String idType;

    @ApiModelProperty("联系方式")
    String phonenumber;

}
