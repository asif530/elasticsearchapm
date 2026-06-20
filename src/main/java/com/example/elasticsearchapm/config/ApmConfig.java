package com.example.elasticsearchapm.config;

import co.elastic.apm.attach.ElasticApmAttacher;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Configuration
public class ApmConfig {

    @Value("${elastic.apm.enabled:true}")
    private boolean apmEnabled;

    @Value("${elastic.apm.server-url:http://localhost:8200}")
    private String serverUrl;

    @Value("${elastic.apm.service-name:elasticsearchapm}")
    private String serviceName;

    @Value("${elastic.apm.application-packages:com.example.elasticsearchapm}")
    private String applicationPackages;

    @Value("${elastic.apm.environment:development}")
    private String environment;

    @PostConstruct
    public void init() {
        if (apmEnabled) {
            Map<String, String> apmProps = new HashMap<>();
            apmProps.put("server_url", serverUrl);
            apmProps.put("service_name", serviceName);
            apmProps.put("application_packages", applicationPackages);
            apmProps.put("environment", environment);
            apmProps.put("capture_headers", "true");
            apmProps.put("capture_body", "all");

            log.info("Attaching Elastic APM agent with service name: {}", serviceName);
            try {
                ElasticApmAttacher.attach(apmProps);
                log.info("Elastic APM agent attached successfully");
            } catch (Exception e) {
                log.warn("Failed to attach Elastic APM agent: {}", e.getMessage());
            }
        } else {
            log.info("Elastic APM is disabled");
        }
    }
}
