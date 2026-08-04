package com.br.study.spring_ai.service;

import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SafeGuardAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import com.br.study.spring_ai.config.adivisor.AuditTokenUsageAdvisor;

@Service
public class OrderSupportAIAssistantService {

    private final ChatClient openAIChatClient;

    public OrderSupportAIAssistantService(ChatClient openAIChatClient) {
        this.openAIChatClient = openAIChatClient;
    }

    @Value("classpath:prompts/order_system_template.st")
    private Resource orderSystemPrompt;

    @Value("classpath:prompts/order_user_template.st")
    private Resource orderUserPrompt;

    @Value("classpath:prompts/order_system_policy.st")
    private Resource orderSystemPolicyPrompt;

    public String assistOrderSupport(String customerName, String orderId, String customerMessage) {
        return openAIChatClient
                .prompt()
                .system(orderSystemPrompt)
                .user(promptUserSpec -> promptUserSpec.text(orderUserPrompt)
                        .param("customerName", customerName)
                        .param("orderId", orderId)
                        .param("customerMessage", customerMessage))
                .call()
                .content();
    }

    public String talkToAISupport(String customerName, String orderId, String customerMessage) {
        SafeGuardAdvisor safeGuardAdvisor = SafeGuardAdvisor.builder()
        .sensitiveWords(List.of("senha", "token", "chave privada"))
        .failureResponse("Não envie dados confidenciais pelo chat.")
        .order(1)
        .build();

        return openAIChatClient
                .prompt()
                .advisors(List.of(new SimpleLoggerAdvisor(), safeGuardAdvisor, new AuditTokenUsageAdvisor()))
                .system(orderSystemPolicyPrompt)
                .user(promptUserSpec -> promptUserSpec.text(orderUserPrompt)
                        .param("customerName", customerName)
                        .param("orderId", orderId)
                        .param("customerMessage", customerMessage))
                .call()
                .content();
    }

}
