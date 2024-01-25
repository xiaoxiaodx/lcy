package com.lcy.ky.entity.http;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DateRange  implements Serializable {

    @ApiModelProperty("起始时间")
    @JsonFormat(pattern = "yyyy-MM-dd")
    LocalDate startD;
    @ApiModelProperty("结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd")
    LocalDate endD;

}