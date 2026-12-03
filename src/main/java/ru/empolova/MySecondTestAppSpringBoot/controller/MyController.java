package ru.empolova.MySecondTestAppSpringBoot.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import ru.empolova.MySecondTestAppSpringBoot.model.Request;
import ru.empolova.MySecondTestAppSpringBoot.model.Response;
import ru.empolova.MySecondTestAppSpringBoot.service.FeedbackService;

@Slf4j
@RestController
public class MyController {

    private final FeedbackService feedbackService;

    public MyController(FeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    @PostMapping(value = "/feedback")
    public ResponseEntity<Response> feedback(@Valid @RequestBody Request request,
                                             BindingResult bindingResult) {
        log.info("request: {}", request);
        Response response = feedbackService.process(request, bindingResult);
        log.info("response sent: {}", response);
        return new ResponseEntity<>(response, response.getErrorCode().getHttpStatus());
    }
}
