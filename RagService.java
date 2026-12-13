package com.contractiq.service;

import com.contractiq.dto.AskResponse;
import com.contractiq.entity.ContractChunk;
import com.contractiq.repository.ContractChunkRepository;
import lombok.RequiredArgsConstructor;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RagService {

    private final ContractChunkRepository chunkRepository;

    @Value("${openai.api-key}")
    private String apiKey;

    @Value("${openai.model}")
    private String model;

    public AskResponse ask(Long contractId, String question) throws Exception {
        // 1. Get all chunks of this contract
        List<ContractChunk> chunks = chunkRepository.findByContract_IdOrderByChunkIndexAsc(contractId);

        if (chunks.isEmpty()) {
            throw new RuntimeException("No content found for this contract. Upload and process first.");
        }

        // 2. Build context (simple version: first 6–8 chunks)
        String context = chunks.stream()
                .limit(8)
                .map(ContractChunk::getContent)
                .collect(Collectors.joining("\n\n"));

        // 3. Call LLM
        String answer = callOpenAI(question, context);

        // 4. Simple sources
        List<String> sources = chunks.stream()
                .limit(3)
                .map(c -> "Chunk " + c.getChunkIndex() + (c.getPageNumber() != null ? " (Page " + c.getPageNumber() + ")" : ""))
                .collect(Collectors.toList());

        return AskResponse.builder()
                .answer(answer)
                .sources(sources)
                .build();
    }

    private String callOpenAI(String question, String context) throws Exception {
        OkHttpClient client = new OkHttpClient();

        String prompt = """
            You are a contract assistant. Answer ONLY from the given contract text.
            If the answer is not present, say "Not found in the contract."
            
            Contract Text:
            %s
            
            Question: %s
            
            Give a clear, short answer.
            """.formatted(context, question);

        String jsonBody = """
            {
              "model": "%s",
              "messages": [
                {"role": "user", "content": %s}
              ],
              "temperature": 0.2
            }
            """.formatted(model, toJsonString(prompt));

        Request request = new Request.Builder()
                .url("https://api.openai.com/v1/chat/completions")
                .addHeader("Authorization", "Bearer " + apiKey)
                .addHeader("Content-Type", "application/json")
                .post(RequestBody.create(jsonBody, MediaType.parse("application/json")))
                .build();

        try (Response response = client.newCall(request).execute()) {
            String body = response.body().string();
            // Simple extraction (for college project)
            int start = body.indexOf("\"content\":\"") + 11;
            int end = body.indexOf("\"", start);
            if (start > 10 && end > start) {
                return body.substring(start, end)
                        .replace("\\n", "\n")
                        .replace("\\\"", "\"");
            }
            return "Could not parse AI response. Raw: " + body;
        }
    }

    private String toJsonString(String text) {
        return "\"" + text.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "") + "\"";
    }
}