package com.emobile.springtodo.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.info.Info;
import org.springframework.boot.actuate.info.InfoContributor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;

@Component
public class AppInfoContributor implements InfoContributor {

    @Value("${spring.application.name}")
    private String appName;

    @Override
    public void contribute(Info.Builder builder) {
        builder.withDetail("application", Map.of(
                "name", appName,
                "description", "Todo Management Application",
                "version", "1.0.0",
                "startupTime", Instant.now().toString()
        ));
    }
}
