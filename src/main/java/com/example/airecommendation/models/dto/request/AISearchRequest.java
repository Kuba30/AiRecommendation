package com.example.airecommendation.models.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AISearchRequest implements Serializable {

    @NotBlank(message = "Main query is required")
    private String query;

    @Valid
    @NotNull(message = "Question-answer pairs are required")
    private List<QuestionAnswer> qaPairs;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class QuestionAnswer implements Serializable {
        @NotBlank(message = "Question is required")
        private String question;

        @NotNull(message = "Answers list is required")
        private List<String> answers;
    }
}
