package com.lcy.lt.config;

import com.lcy.lt.entity.log.ForcePay;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Serializable;



public class MyLogger implements Serializable {


    public static Logger payLogger(){
        return LoggerFactory.getLogger("Payment");
    }

    public static Logger forcePayLogger(){
        return LoggerFactory.getLogger(ForcePay.class);
    }

    public static Logger payExpireLogger(){
        return LoggerFactory.getLogger("PayExpire");
    }
}
