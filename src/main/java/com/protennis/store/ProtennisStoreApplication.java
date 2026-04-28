package com.protennis.store;

import com.protennis.store.common.config.StorageProperties;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;

@SpringBootApplication
@EnableConfigurationProperties(StorageProperties.class)
public class ProtennisStoreApplication {

	public static void main(String[] args) {
		SpringApplication.run(ProtennisStoreApplication.class, args);
	}

}