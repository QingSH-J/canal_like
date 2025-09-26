package com.example.canal_like.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import lombok.Data;

@Data
@ConfigurationProperties(prefix = "canal-like")
@Configuration
public class BinLogConfig {
    private MySQL mysql = new MySQL();
    private Binlog binlog = new Binlog();
    private Filter filter = new Filter();
    private Kafka kafka = new Kafka();
    private Redis redis = new Redis();

    @Data
    public static class MySQL {
        private String host;
        private int port;
        private String username;
        private String password;
        private int serverId;
        private String charset;
    }

    @Data
    public static class Binlog {
        private String filename;
        private long position;
        private boolean keepAlive;
        private long keepAliveInterval;
    }

    @Data
    public static class Filter {
        private String includeDatabases;
        private String excludeTables;
        private String includeEventTypes;
    }

    @Data
    public static class Kafka {
        private String topic;
        private String topicPrefix;
    }

    @Data
    public static class Redis {
        private String positionKey;
        private long saveInterval;
    }
}
