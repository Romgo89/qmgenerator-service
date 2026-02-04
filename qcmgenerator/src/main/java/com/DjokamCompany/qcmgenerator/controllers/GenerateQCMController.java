package com.DjokamCompany.qcmgenerator.controllers;

import com.DjokamCompany.qcmgenerator.dtos.GenerateQCMRequestDto;
import com.DjokamCompany.qcmgenerator.dtos.QuestionDto;
import com.DjokamCompany.qcmgenerator.services.GenerateQCMService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@CrossOrigin(origins = "*")
@RestController
public class GenerateQCMController {

    private final GenerateQCMService generateQCMService;

    public GenerateQCMController(GenerateQCMService generateQCMService) {
        this.generateQCMService = generateQCMService;
    }

    @PostMapping("/generate-qcm")
    public QuestionDto[] generateQCM(
            @RequestBody()GenerateQCMRequestDto generateQCMRequestDto)
    {
        //service.generate()<
        return generateQCMService.generateQCM(generateQCMRequestDto);
    }

}
