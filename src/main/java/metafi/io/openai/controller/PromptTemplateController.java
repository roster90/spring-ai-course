package metafi.io.openai.controller;


import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class PromptTemplateController {
    private final ChatClient openAiChatClient;

    public PromptTemplateController(@Qualifier("chatClient") ChatClient openAiChatClient) {
        this.openAiChatClient = openAiChatClient;
    }

    @Value("classpath:/promptTemplates/userPromptTemplate.st")
    Resource userPromptTemplate;


    @GetMapping("/email")
    public String chat(@RequestParam("customerName") String customerName, @RequestParam("customerMessage") String customerMessage){

        return  openAiChatClient.prompt().system(
                """
                        You are professional customer service assistant which helps drafting the response""").user(
                                promptUserSpec -> promptUserSpec.text(userPromptTemplate).param("customerName", customerName).param("customerMessage", customerMessage)
        ).call().content();

    }

    @GetMapping("/prompt")
    public String promptStuffing(@RequestParam("message") String message){

        return  openAiChatClient.prompt().options(OpenAiChatOptions.builder().model(OpenAiApi.ChatModel.CHATGPT_4_O_LATEST).
                build()).system(userPromptTemplate).user(message).call().content();

    }
}
