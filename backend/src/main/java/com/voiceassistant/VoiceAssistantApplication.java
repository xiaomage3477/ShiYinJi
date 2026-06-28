package com.voiceassistant;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@MapperScan("com.voiceassistant.mapper")
@EnableAsync
public class VoiceAssistantApplication {
    public static void main(String[] args) {
        SpringApplication.run(VoiceAssistantApplication.class, args);
    }
}
