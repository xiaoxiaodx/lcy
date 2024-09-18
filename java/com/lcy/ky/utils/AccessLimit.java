package com.lcy.ky.utils;

import java.lang.annotation.*;

/**
 * @author lep
 * @date 2022-08-05 15:41
 */
@Documented
@Inherited
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface AccessLimit {

    /**
     * 在  指定 apiCycle 周期内, 最大只能请求 urlMaxCount 次
     *
     * @return
     */
    //    秒
    int apiCycle() default 0;

    //    最大数量
    int apiMaxCount() default 1;

    /**
     * 在  urlTokenCycle 秒内 , 单个会话（单人）最大只能请求 urlTokenMaxCount 次
     *
     * @return
     */
    int apiTokenCycle() default 0;

    int apiTokenMaxCount() default 1;


}
