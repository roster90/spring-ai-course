package metafi.io.openai;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class OpenaiApplication {

	public static void main(String[] args) {

		SpringApplication.run(OpenaiApplication.class, args);
	}

	@Bean
	CommandLineRunner verifyOpenAiKeyOnStartup() {
		return args -> {
			Logger log = LoggerFactory.getLogger(OpenaiApplication.class);
			String key = System.getenv("OPENAI_API_KEY");
			if (key == null || key.isBlank()) {
				log.warn("OPENAI_API_KEY is NOT set or empty. OpenAI features will fail to initialize.");
			} else {
				String masked = key.length() <= 8
						? "****"
						: "****" + key.substring(key.length() - 4);
				log.info("OPENAI_API_KEY detected (masked): {}", masked);
			}
		};
	}

}
