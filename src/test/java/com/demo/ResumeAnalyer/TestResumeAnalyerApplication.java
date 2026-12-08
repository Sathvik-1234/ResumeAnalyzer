package com.demo.ResumeAnalyer;

import org.springframework.boot.SpringApplication;

public class TestResumeAnalyerApplication {

	public static void main(String[] args) {
		SpringApplication.from(ResumeAnalyerApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
