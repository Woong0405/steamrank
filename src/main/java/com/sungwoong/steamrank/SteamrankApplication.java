package com.sungwoong.steamrank;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SteamrankApplication {

	public static void main(String[] args) {
		SpringApplication.run(SteamrankApplication.class, args);
	}

}
