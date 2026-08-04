package com.br.study.spring_ai.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.stereotype.Service;

import com.br.study.spring_ai.config.adivisor.AuditTokenUsageAdvisor;

@Service
public class MultiModelChatService {

    private final ChatClient openAIChatClient;
    private final ChatClient ollamaChatClient;
    private final ChatClient openAIChatClientWithChatMemory;

    public MultiModelChatService(ChatClient openAIChatClient, ChatClient ollamaChatClient, ChatClient openAIChatClientWithChatMemory) {
        this.openAIChatClient = openAIChatClient;
        this.ollamaChatClient = ollamaChatClient;
        this.openAIChatClientWithChatMemory = openAIChatClientWithChatMemory;
    }

    public String chatWithOpenAI(String message) {
        return openAIChatClient
                .prompt(message)
                .call()
                .content();
    }

    /**
     * Envia uma mensagem para o modelo Ollama e retorna a resposta gerada.
     *
     * @param message a mensagem/prompt enviada pelo usuário
     * @return o conteúdo da resposta gerada pelo modelo
     *
     * Opções configuradas:
     * - model("llama3.1:8b")   : modelo Ollama utilizado (LLaMA 3.1 com 8B de parâmetros)
     * - numCtx(2048)           : tamanho da janela de contexto em tokens (histórico + prompt + resposta)
     * - numPredict(200)        : número máximo de tokens a serem gerados na resposta
     * - keepAlive("30m")       : mantém o modelo carregado na memória por 30 minutos após o último uso
     */
    public String chatWithOllama(String message) {
        return ollamaChatClient
                .prompt(message)
                .options(OllamaChatOptions.builder()
                        .model("llama3.1:8b")
                        .numCtx(2048)
                        .numPredict(200)
                        .keepAlive("30m"))
                .call()
                .content();
    }

    public String chatWithOpenAIAndChatMemory(String message, String conversationId) {
        return openAIChatClientWithChatMemory
                .prompt(message)
                .advisors(new AuditTokenUsageAdvisor())
                .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, conversationId))
                .call()
                .content();
    }
}
