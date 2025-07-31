package com.lcy.lt.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Data
public class RedisUserInfoEntity implements Serializable {


    @ApiModelProperty("唯一id")
    private Integer id;

//    @ApiModelProperty("上级id")
//    private Integer parentId;

    private String username;

//    @ApiModelProperty("角色")
//    private String role;


    private String name;

    private String password;

    private String idCard;

    private String bankCardNumber;

    private String phone;

    private String token;

    private String role;

    @ApiModelProperty(value = "逻辑删除",hidden = true)
    @TableField("delete_flag")
    @TableLogic
    @JsonIgnore
    private Byte deleteFlag;



}
