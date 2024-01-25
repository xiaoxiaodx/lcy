package com.lcy.ky.entity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

@Data
@ApiModel(value = "登录用户参数", description = "")
public class LoginUser implements Serializable {

    @ApiModelProperty("账号密码")
    @NotBlank
    private String username;

    @NotBlank
    @ApiModelProperty("密码")
    private String password;

//    @NotBlank
//    @ApiModelProperty("验证码")
//    private String code;

}
