package com.mldtech.nilapp;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class SwaggerStartupLogger {

    @Value("${server.port:8082}")
    private String port;

    @EventListener(ApplicationReadyEvent.class)
    public void logSwaggerUrls() {
        log.info("==========================================================");
        log.info("Swagger UI:   http://localhost:{}/swagger-ui/index.html", port);
        log.info("OpenAPI YAML: http://localhost:{}/v3/api-docs.yaml", port);
        log.info("==========================================================");
    }
}

