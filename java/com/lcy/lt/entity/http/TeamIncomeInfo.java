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

    @ApiModelProperty("推广奖励")
    BigDecimal promotionReward = BigDecimal.valueOf(0);

    @ApiModelProperty("业绩奖励")
    BigDecimal achievenmentReward = BigDecimal.valueOf(0);

    @ApiModelProperty("推广人数")
    Integer invitationCount = 0;


    @ApiModelProperty("时间")
    @JsonFormat(pattern = "yyyy-MM-dd")
    LocalDate incomeTime;

    @ApiModelProperty("订单数量")
    Integer orderCount = 0;

    @ApiModelProperty("一级奖励")
    List<TeamIncomeInfo> levl1;

    @ApiModelProperty("一级奖励")
    List<TeamIncomeInfo> levl2;

    @ApiModelProperty("一级奖励")
    List<TeamIncomeInfo> levl3;
}
