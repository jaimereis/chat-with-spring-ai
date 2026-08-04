package com.br.study.spring_ai.config.adivisor;

import java.time.Duration;
import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatResponse;

public class AuditTokenUsageAdvisor implements CallAdvisor {

    Logger logger = LoggerFactory.getLogger(AuditTokenUsageAdvisor.class);

    @Override
    public ChatClientResponse adviseCall(ChatClientRequest chatClientRequest, CallAdvisorChain callAdvisorChain) {

        Instant inicio = Instant.now();
        logger.info("Chamando LLM - Horário de início: {}", inicio);

        ChatClientResponse chatClientResponse = callAdvisorChain.nextCall(chatClientRequest);

        long duracaoMs = Duration.between(inicio, Instant.now()).toMillis();
        logger.info("Chamada LLM concluída - Tempo total: {} ms", duracaoMs);

        ChatResponse chatResponse = chatClientResponse.chatResponse();
        if (chatResponse != null) {
            Usage usage = chatResponse.getMetadata().getUsage();
            
            if (usage != null) {
                
                int inputToken = usage.getPromptTokens();
                int outputToken = usage.getCompletionTokens();
                int totalTokens = usage.getTotalTokens();

                logger.info("Tokens Usados - Tokens de entrada: {}, Tokens de saída: {}, Total de Tokens: {}",
                        inputToken, outputToken, totalTokens);
            }
        }

        return chatClientResponse;
    }

    @Override
    public String getName() {
        return "AuditTokenUsageAdvisor";
    }

    @Override
    public int getOrder() {
        return 2;
    }

}
