package com.PodCarthage.FlexBidaya;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableCaching       // ← active le cache
@EnableScheduling    // ← active le refresh automatique
@SpringBootApplication
public class FlexBidayaApplication {

	public static void main(String[] args) {
		SpringApplication.run(FlexBidayaApplication.class, args);
	}

}
