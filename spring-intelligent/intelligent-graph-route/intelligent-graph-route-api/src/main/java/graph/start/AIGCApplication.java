package graph.start; // 注意：包不要写错了

import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import java.net.UnknownHostException;

// 日志配置
@Slf4j
//主程序入口
@SpringBootApplication
// 扫描mapper接口
@MapperScan(basePackages = {"graph.mapper"})
public class AIGCApplication {
    public static void main(String[] args) throws UnknownHostException {
        SpringApplication.run(AIGCApplication.class, args);
        log.info("开启成功");
    }
}