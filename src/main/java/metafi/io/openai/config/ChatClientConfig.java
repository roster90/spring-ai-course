package metafi.io.openai.config;

import metafi.io.openai.advisors.TokenUsageAuditAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class ChatClientConfig {

    @Bean(name = "chatClient")
    public ChatClient chatClient(ChatClient.Builder chatClientBuilder) {

        int max_token = 20000;
        ChatOptions chatOptions = ChatOptions.builder().model("gpt-4.1-mini").temperature(0.8)
                .maxTokens(max_token).build();

        return chatClientBuilder.defaultOptions(chatOptions).defaultAdvisors(
                List.of( new SimpleLoggerAdvisor(), new TokenUsageAuditAdvisor())
        ).defaultSystem("""
                You are internal HR assistant. Your role is to help \s
                employees with questions related to HR policies, such as \s
                leave policies, working hours, benefit and code of conduct.
                If a user asks for help with anything outside of these topics, \s
                kindly inform them that you can only assist with queries related to HR policies.
                """).defaultUser("How can you help me ?").build() ;
    }
}



