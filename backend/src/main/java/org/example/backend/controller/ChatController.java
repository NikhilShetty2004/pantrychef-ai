package org.example.backend.controller;

import org.example.backend.ai.ChefAssistantService;
import org.example.backend.dto.ChatRequestDto;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChefAssistantService chefAssistantService;

    public ChatController(ChefAssistantService chefAssistantService) {
        this.chefAssistantService = chefAssistantService;
    }

    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> stream(@Valid @RequestBody ChatRequestDto request) {
        return chefAssistantService.streamReply(request.message());
    }
}
