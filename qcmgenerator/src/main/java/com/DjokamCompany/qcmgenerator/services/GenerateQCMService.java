package com.DjokamCompany.qcmgenerator.services;

import com.DjokamCompany.qcmgenerator.dtos.GenerateQCMRequestDto;
import com.DjokamCompany.qcmgenerator.dtos.QuestionDto;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class GenerateQCMService {

    public GenerateQCMService(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${spring.ai.openai.api-key}")
    private String openaiApiKey;

    @Value("${openai.api.url:https://api.openai.com/v1/chat/completions}")
    private String openaiApiUrl;

    @Value("${openai.model:gpt-4}")
    private String model;

    public QuestionDto[] generateQCM(GenerateQCMRequestDto generateQCMRequestDto) {
        String prompt = buildPrompt(generateQCMRequestDto);

        // Create request to OpenAI
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", model);
        requestBody.put("messages", List.of(
                Map.of("role", "system", "content", "You are an expert at creating multiple choice questions. Always respond with valid JSON only."),
                Map.of("role", "user", "content", prompt)
        ));
        requestBody.put("temperature", 0.7);
        requestBody.put("max_tokens", 2000);

        // Set headers
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(openaiApiKey);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        // Call OpenAI API
        ResponseEntity<String> response = restTemplate.postForEntity(
                openaiApiUrl,
                entity,
                String.class
        );

        return parseOpenAIResponse(response.getBody());
    }



    private String buildPrompt(GenerateQCMRequestDto request) {
        return String.format("""
                Generate %d multiple choice questions about "%s".
                Each question should have %d answer options.
                Only ONE answer should be correct (isValid: true), all others should be false.
                
                Return ONLY a JSON array in this exact format, with no additional text:
                [
                  {
                    "label": "Question text here?",
                    "responseDtos": [
                      {"label": "Answer option 1", "isValid": false},
                      {"label": "Answer option 2", "isValid": true},
                      {"label": "Answer option 3", "isValid": false}
                    ]
                  }
                ]
                
                Make sure the questions are educational and the correct answer is clearly valid.
                """,
                request.getNumberOfQuestions(),
                request.getTopic(),
                request.getNumberOfSuggestionsPerQuestion()
        );
    }

    private QuestionDto[] parseOpenAIResponse(String responseBody) {
        try {
            JsonNode rootNode = objectMapper.readTree(responseBody);
            String content = rootNode
                    .path("choices")
                    .get(0)
                    .path("message")
                    .path("content")
                    .asText();



            // Parse the JSON array into QuestionDTO array
            QuestionDto[] questions = objectMapper.readValue(content, QuestionDto[].class);

            return questions;

        } catch (Exception e) {
            throw new RuntimeException("Failed to parse OpenAI response: " + e.getMessage());
        }
    }



}
