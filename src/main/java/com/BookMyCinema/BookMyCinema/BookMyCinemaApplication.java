package com.BookMyCinema.BookMyCinema;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
@EnableScheduling
@SpringBootApplication
public class BookMyCinemaApplication {

	public static void main(String[] args) {
		SpringApplication.run(BookMyCinemaApplication.class, args);
	}

}
