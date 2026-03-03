package metafi.io.openai.controller;


import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.ai.chat.memory.ChatMemory.CONVERSATION_ID;

@RestController
@RequestMapping("/api")
public class RAGController {

    private final ChatClient chatClient;
    private final VectorStore vectorStore;

    private final ChatClient webChatSearchClient;

    @Value("classpath:/promptTemplates/systemPromptRandomDataTemplate.st")
    Resource randomDataTemplate;

    @Value("classpath:/promptTemplates/systemHrPromptTemplate.st")
    Resource hrPromptTemplate;

    public RAGController(@Qualifier("chatMemoryChatClient")  ChatClient chatClient,
                         @Qualifier("webSearchRAGChatClient")  ChatClient webChatSearchClient,
                         VectorStore vectorStore) {
        this.chatClient = chatClient;
        this.vectorStore = vectorStore;
        this.webChatSearchClient = webChatSearchClient;
    }

    @GetMapping("/random/chat")
    public ResponseEntity<String> chatVector(@RequestHeader("username") String username, @RequestParam("message") String message){

        SearchRequest searchReqeust =  SearchRequest.builder().query(message).topK(3).similarityThreshold(0.5).build();

        List<Document> similarDocs =  vectorStore.similaritySearch(searchReqeust);

        String similarContext =    similarDocs.stream().map(Document::getText).collect(Collectors.joining(System.lineSeparator()));

        String answers = chatClient.prompt().system(promptSystemSpec -> promptSystemSpec.text(randomDataTemplate)
                .param("documents", similarContext)
        ).advisors(a-> a.param(CONVERSATION_ID, username)).user(message).call().content();

        return ResponseEntity.ok(answers);
    }

    @GetMapping("/document/chat")
    public ResponseEntity<String> documentChat(@RequestHeader("username") String username, @RequestParam("message") String message){

//        SearchRequest searchReqeust = SearchRequest.builder().query(message).topK(3).similarityThreshold(0.5).build();
//
//        List<Document> similarDocs =  vectorStore.similaritySearch(searchReqeust);
//
//        String similarContext =    similarDocs.stream().map(Document::getText).collect(Collectors.joining(System.lineSeparator()));

        String answers = chatClient.prompt()
//                .system(promptSystemSpec -> promptSystemSpec.text(hrPromptTemplate)
//                .param("documents", similarContext))
                .advisors(a-> a.param(CONVERSATION_ID, username)).user(message).call().content();

        return ResponseEntity.ok(answers);
    }

    @GetMapping("/web-search/chat")
    public ResponseEntity<String> webSearchChat(@RequestHeader("username") String username, @RequestParam("message") String message){

        String answers = webChatSearchClient.prompt()
                .advisors(a-> a.param(CONVERSATION_ID, username))
                .user(message).call().content();

        return ResponseEntity.ok(answers);
    }
}
