package audio;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

// 日志配置
@Slf4j
@SpringBootApplication

public class AudioApplication {
    public static void main(String[] args){
        SpringApplication.run(AudioApplication.class, args);
        log.info("开启成功");
    }
}
