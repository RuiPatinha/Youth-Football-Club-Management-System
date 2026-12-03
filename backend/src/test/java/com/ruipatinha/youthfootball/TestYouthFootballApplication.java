package com.ruipatinha.youthfootball;

import org.springframework.boot.SpringApplication;

public class TestYouthFootballApplication {

	public static void main(String[] args) {
		SpringApplication.from(YouthFootballApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
