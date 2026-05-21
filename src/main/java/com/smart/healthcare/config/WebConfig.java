package com.smart.healthcare.config;

import com.smart.healthcare.entity.Role;
import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.core.convert.converter.Converter;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverter(new Converter<String, Role>() {
            @Override
            public Role convert(String source) {
                return Role.fromString(source);
            }
        });
    }
}