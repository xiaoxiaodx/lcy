//package com.lcy.ky.controller;
//
//
//import com.lcy.ky.entity.http.StringEntity;
//import com.lcy.ky.response.ResponseInfo;
//import io.swagger.annotations.Api;
//import io.swagger.annotations.ApiOperation;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//import org.springframework.web.multipart.MultipartFile;
//
//import javax.servlet.ServletOutputStream;
//import javax.servlet.http.HttpServletResponse;
//import java.io.File;
//import java.io.FileInputStream;
//import java.io.IOException;
//import java.text.SimpleDateFormat;
//import java.util.Date;
//
//@RestController
//@RequestMapping("/file")
//public class FileController {
//
//    private final Logger log = LoggerFactory.getLogger(this.getClass());
//
//
//    private String uploadimagePath = "/usr/local/ky/image/";
//
//    @GetMapping("/upload")
//    @ApiOperation("文件上传,返回url")
//    public ResponseInfo<StringEntity> upload(MultipartFile multipartFile) {
//
//        log.info("上传的文件:" + multipartFile);
//
//        long time = new Date().getTime();
//        //保存文件名
//        String fileName = multipartFile.getOriginalFilename();
//        //只取后缀
//        fileName = time + fileName.substring(fileName.lastIndexOf("."));
//        //文件按日期分区
//        SimpleDateFormat df = new SimpleDateFormat("yyyyMMdd");//设置日期格式
//        //日期路径
//        String datePath = df.format(new Date());
//
//        //最终文件夹之前的路径都需要创建
//        String[] dirs = (uploadimagePath + datePath).split("/");
//        String createDirs = System.getProperty("user.dir");
//        for (int i = 0; i < dirs.length; i++) {
//            String dirstr = dirs[i];
//            if (dirstr != null && dirstr != "") {
//                createDirs += File.separator + dirstr + File.separator;
//                File dir = new File(createDirs);
//                if (!dir.exists()) {
//                    if (!dir.mkdir()) {
//                        log.info("目录创建失败");
//                        return ResponseInfo.fail("目录创建失败");
//                    }
//                }
//            }
//        }
//
//        log.info("系统路径:" + System.getProperty("user.dir"));
//        log.info("fileName:" + fileName);
//
//        //返回的url /delegate/upload/image/
//        String resultPath = "/img/" + datePath + "/" + fileName;
//
//        //本地路径
//        String savePath = uploadimagePath + datePath + "/" + fileName;
//
//        log.info("savePath:" + savePath);
//        log.info("resultPath:" + resultPath);
//        //创建文件
//        File newFile = new File(savePath);
//        //保存
//        try {
//            multipartFile.transferTo(newFile);
//        } catch (IOException e) {
//            return ResponseInfo.fail("文件保存失败");
//        }
//        return ResponseInfo.success(new StringEntity(resultPath));
//    }
//
//
////    @GetMapping("/upload")
////    @ApiOperation("文件上传,返回url")
////    public ResponseInfo<List<> upload(MultipartFile multipartFile) {
////
////
////    }
//
//}
//
//
