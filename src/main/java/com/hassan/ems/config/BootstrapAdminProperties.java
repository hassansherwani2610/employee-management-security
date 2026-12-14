package com.hassan.ems.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "ems.security.bootstrap-admin")
public class BootstrapAdminProperties {

    private String email;

    private String password;
}