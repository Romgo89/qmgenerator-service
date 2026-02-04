package com.DjokamCompany.qcmgenerator.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GenerateQCMRequestDto {
    String topic;
    Long numberOfQuestions;
    Long numberOfSuggestionsPerQuestion;
}
