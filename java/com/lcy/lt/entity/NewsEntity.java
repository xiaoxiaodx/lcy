package com.lcy.lt.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 
 * </p>
 *
 * @author dmj
 * @since 2024-09-21
 */
@Getter
@Setter
@TableName("lt_news")
@ApiModel(value = "NewsEntity对象", description = "")
public class NewsEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @ApiModelProperty("标题")
    @TableField("title")
    private String title;

    @ApiModelProperty("内容")
    @TableField("content")
    private String content;

    @ApiModelProperty("资源链接")
    @TableField("uri")
    private String uri;

    @ApiModelProperty("图片链接")
    @TableField("image")
    private String image;

    @ApiModelProperty("阅读次数")
    @TableField("read_count")
    private String readCount;

    @ApiModelProperty("逻辑删除")
    @TableField("delete_flag")
    @TableLogic
    private Byte deleteFlag;
}
