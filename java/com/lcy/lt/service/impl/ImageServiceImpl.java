package com.lcy.lt.service.impl;

import com.lcy.lt.entity.ImageEntity;
import com.lcy.lt.mapper.ImageMapper;
import com.lcy.lt.service.ImageService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.ArrayList;
import java.util.List;


/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author dmj
 * @since 2024-01-29
 */
@Service
public class ImageServiceImpl extends ServiceImpl<ImageMapper, ImageEntity> implements ImageService {


    Logger logger = LoggerFactory.getLogger(this.getClass());
    @Override
    public List<ImageEntity> banner() {
        File bannerDir= new File("/usr/local/ky/img/banner/");


        List<ImageEntity> bannerList = new ArrayList<>();
        File[] file = bannerDir.listFiles();

        if(file != null && file.length>0){

            for (int i=0;i< file.length;i++){

                File f = file[i];
                ImageEntity imageEntity = new ImageEntity();
                imageEntity.setName("轮播图"+i);
                imageEntity.setPath("/img/banner/"+f.getName());
                imageEntity.setDescribes("轮播图"+i);
                bannerList.add(imageEntity);

//                logger.info("轮播图文件路径:"+f.getAbsolutePath() + " 文件名:"+f.getName());
            }

        }

        return bannerList;
    }

    @Override
    public List<ImageEntity> onlineCustomerService() {
        File bannerDir= new File("/usr/local/ky/img/onlineCustomerService/");


        List<ImageEntity> bannerList = new ArrayList<>();
        File[] file = bannerDir.listFiles();

        if(file != null && file.length>0){

            for (int i=0;i< file.length;i++){

                File f = file[i];
                ImageEntity imageEntity = new ImageEntity();
                imageEntity.setName("在线客服"+i);
                imageEntity.setPath("/img/onlineCustomerService/"+f.getName());
                imageEntity.setDescribes("在线客服"+i);
                bannerList.add(imageEntity);

                logger.info("在线客服文件路径:"+f.getAbsolutePath() + " 文件名:"+f.getName());
            }
        }

        return bannerList;
    }
}
