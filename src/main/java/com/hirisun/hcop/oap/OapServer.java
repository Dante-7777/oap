package com.hirisun.hcop.oap;

import com.hirisun.hcop.starter.mongo.annotation.EnableMongoRepository;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * @author: baiMl
 * @title: OapServer
 * @projectName: 海联可观测平台V3.0
 * @depart 软件事业部
 * @description:
 * @date: 2023/12/29 10:31 (星期五)
 * @since V2.0
 */
@SpringBootApplication
@EnableFeignClients
@EnableMongoRepository("com.hirisun.hcop.**.repo*")
public class OapServer {

    public static void main(String[] args) {
        SpringApplication.run(OapServer.class, args);
    }
}
