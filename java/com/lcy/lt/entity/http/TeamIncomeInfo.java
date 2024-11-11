package com.lcy.lt.entity.http;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@ApiModel(value = "团队收益信息", description = "")
public class TeamIncomeInfo implements Serializable {


    @ApiModelProperty("用户id")
    Integer userId;

    @ApiModelProperty("用户手机")
    String phone;

    @ApiModelProperty("用户姓名")
    String name;

    @ApiModelProperty("会员登记")
    String memberLevel;

    @ApiModelProperty("佣金")
    BigDecimal kickback = BigDecimal.valueOf(0);

    @ApiModelProperty("邀请人数")
    Integer invitationCount = 0;

    @ApiModelProperty("邀请订单")
    Integer orderCount = 0;

    @ApiModelProperty("今日新增")
    Integer increaseToday = 0;

    @ApiModelProperty("今日业绩")
    BigDecimal incomeToday = BigDecimal.valueOf(0);


    @ApiModelProperty("一级奖励")
    List<TeamIncomeInfo> level1;

    @ApiModelProperty("二级奖励")
    List<TeamIncomeInfo> level2;

    @ApiModelProperty("三级奖励")
    List<TeamIncomeInfo> level3;


    @ApiModelProperty("时间")
    @JsonFormat(pattern = "yyyy-MM-dd")
    LocalDate incomeTime;
}
