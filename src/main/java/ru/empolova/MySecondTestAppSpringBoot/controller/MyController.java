package ru.empolova.MySecondTestAppSpringBoot.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import ru.empolova.MySecondTestAppSpringBoot.exception.UnsupportedCodeException;
import ru.empolova.MySecondTestAppSpringBoot.exception.ValidationFailedException;
import ru.empolova.MySecondTestAppSpringBoot.model.Codes;
import ru.empolova.MySecondTestAppSpringBoot.model.ErrorCodes;
import ru.empolova.MySecondTestAppSpringBoot.model.ErrorMessages;
import ru.empolova.MySecondTestAppSpringBoot.model.Request;
import ru.empolova.MySecondTestAppSpringBoot.model.Response;
import ru.empolova.MySecondTestAppSpringBoot.service.ModifyRequestService;
import ru.empolova.MySecondTestAppSpringBoot.service.ModifyResponseService;
import ru.empolova.MySecondTestAppSpringBoot.service.SendRequestService;
import ru.empolova.MySecondTestAppSpringBoot.service.ValidationService;
import ru.empolova.MySecondTestAppSpringBoot.util.DateTimeUtil;

import java.util.Date;

@Slf4j
@RestController
public class MyController {

    private final ValidationService validationService;
    private final ModifyResponseService modifyResponseService;
    private final ModifyRequestService modifySystemNameRequestService;
    private final ModifyRequestService modifySourceRequestService;
    private final SendRequestService sendRequestService;

    @Autowired
    public MyController(ValidationService validationService,
                        @Qualifier("ModifySystemTimeResponseService") ModifyResponseService modifyResponseService,
                        @Qualifier("ModifySystemNameRequestService") ModifyRequestService modifySystemNameRequestService,
                        @Qualifier("ModifySourceRequestService") ModifyRequestService modifySourceRequestService,
                        SendRequestService sendRequestService) {
        this.validationService = validationService;
        this.modifyResponseService = modifyResponseService;
        this.modifySystemNameRequestService = modifySystemNameRequestService;
        this.modifySourceRequestService = modifySourceRequestService;
        this.sendRequestService = sendRequestService;
    }

    @PostMapping(value = "/feedback")
    public ResponseEntity<Response> feedback(@Valid @RequestBody Request request,
                                             BindingResult bindingResult) {

        // момент получения request Сервисом 1 — от него Сервис 2 считает время
        Date receivedTime = new Date();
        log.info("request: {}", request);

        Response response = Response.builder()
                .uid(request.getUid())
                .operationUid(request.getOperationUid())
                .systemTime(DateTimeUtil.getCustomFormat().format(new Date()))
                .code(Codes.SUCCESS)
                .errorCode(ErrorCodes.EMPTY)
                .errorMessage(ErrorMessages.EMPTY)
                .build();
        log.info("response created: {}", response);

        try {
            validationService.isValid(bindingResult);
            validationService.checkUid(request);
        } catch (ValidationFailedException e) {
            log.error("validation failed: {}", e.getMessage());
            response.setCode(Codes.FAILED);
            response.setErrorCode(ErrorCodes.VALIDATION_EXCEPTION);
            response.setErrorMessage(ErrorMessages.VALIDATION);
            log.info("response with validation error: {}", response);
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        } catch (UnsupportedCodeException e) {
            log.error("unsupported code: {}", e.getMessage());
            response.setCode(Codes.FAILED);
            response.setErrorCode(ErrorCodes.UNSUPPORTED_EXCEPTION);
            response.setErrorMessage(ErrorMessages.UNSUPPORTED);
            log.info("response with unsupported code error: {}", response);
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            log.error("unknown error: {}", e.getMessage(), e);
            response.setCode(Codes.FAILED);
            response.setErrorCode(ErrorCodes.UNKNOWN_EXCEPTION);
            response.setErrorMessage(ErrorMessages.UNKNOWN);
            log.info("response with unknown error: {}", response);
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }

        request.setSystemTime(DateTimeUtil.getCustomFormat().format(receivedTime));
        log.info("request systemTime set to Service 1 receive time: {}", request);
        modifySystemNameRequestService.modify(request);
        modifySourceRequestService.modify(request);
        sendRequestService.send(request);

        response = modifyResponseService.modify(response);
        log.info("response sent: {}", response);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
