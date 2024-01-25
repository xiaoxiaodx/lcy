package com.lcy.ky.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.Serializable;



public class MyLogger implements Serializable {


    public static Logger payLogger(){
        return LoggerFactory.getLogger("Payment");
    }
}
