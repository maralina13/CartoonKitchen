package com.cartoonkitchen.config;

import jakarta.servlet.MultipartConfigElement;
import org.apache.catalina.connector.Connector;
import org.apache.catalina.Context;
import org.apache.tomcat.util.http.fileupload.FileUpload;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.unit.DataSize;
import org.springframework.boot.web.servlet.MultipartConfigFactory;

@Configuration
public class MultipartCustomConfig {

    @Bean
    public MultipartConfigElement multipartConfigElement() {
        MultipartConfigFactory factory = new MultipartConfigFactory();
        factory.setMaxFileSize(DataSize.ofMegabytes(20)); // 20MB на файл
        factory.setMaxRequestSize(DataSize.ofMegabytes(50)); // 50MB на весь запрос
        return factory.createMultipartConfig();
    }

    // 🔧 Настройка Tomcat для поддержки >10 файлов
    @Bean
    public TomcatServletWebServerFactory tomcatFactory() {
        return new TomcatServletWebServerFactory() {
            @Override
            protected void postProcessContext(Context context) {
                context.setAllowCasualMultipartParsing(true);
            }
        };
    }

    @Bean
    public WebServerFactoryCustomizer<TomcatServletWebServerFactory> multipartCustomizer() {
        return factory -> factory.addConnectorCustomizers((Connector connector) -> {
            connector.setProperty("maxParameterCount", "10000");
            connector.setProperty("maxPostSize", "52428800"); // 50MB
            connector.setProperty("maxSavePostSize", "52428800");
            connector.setProperty("fileCountMax", "100");
        });
    }
}
