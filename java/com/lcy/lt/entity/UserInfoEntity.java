package com.lcy.lt.entity;

import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

/**
 * <p>
 * 
 * </p>
 *
 * @author dmj
 * @since 2024-01-11
 */
@Getter
@Setter
@TableName("bc_user_info")
@ApiModel(value = "UserInfoEntity对象", description = "")
public class UserInfoEntity implements Serializable,UserDetails {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @ApiModelProperty("上级")
    @TableField("parent_id")
    private Integer parentId;

    @TableField("username")
    private String username;

    @TableField("password")
    private String password;


    @TableField("clear_password")
    private String clearPassword;


    @ApiModelProperty("角色")
    @TableField("role")
    private String role;



    @TableField("name")
    @ApiModelProperty("姓名")
    private String name;

    @TableField("phone")
    @ApiModelProperty("手机号")
    private String phone;


    @TableField(exist = false)
    @ApiModelProperty(hidden = true)
    private String token;


    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("create_time")
    private LocalDateTime createTime;

    @ApiModelProperty(value = "逻辑删除",hidden = true)
    @TableField("delete_flag")
    @TableLogic
    @JsonIgnore
    private Byte deleteFlag;

    @ApiModelProperty(value = "角色列表",hidden = true)
    @TableField(exist = false)
    private List<RoleEntity> roles;

    @Override
    @ApiModelProperty(hidden = true)
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return roles;
    }

    @Override
    @ApiModelProperty(hidden = true)
    public boolean isAccountNonExpired() {
        return true;
    }//账号没有过期？

    @Override
    @ApiModelProperty(hidden = true)
    public boolean isAccountNonLocked() {
        return true;
    }//账号没有锁住？

    @Override
    @ApiModelProperty(hidden = true)
    public boolean isCredentialsNonExpired() {
        return true;
    }//密码没有过期？

    @Override
    @ApiModelProperty(hidden = true)
    public boolean isEnabled() {
        return true;
    }//账号能用？
}
