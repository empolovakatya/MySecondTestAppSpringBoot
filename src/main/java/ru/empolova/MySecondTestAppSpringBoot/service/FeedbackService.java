package ru.empolova.MySecondTestAppSpringBoot.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.validation.BindingResult;
import ru.empolova.MySecondTestAppSpringBoot.exception.UnsupportedCodeException;
import ru.empolova.MySecondTestAppSpringBoot.exception.ValidationFailedException;
import ru.empolova.MySecondTestAppSpringBoot.model.Codes;
import ru.empolova.MySecondTestAppSpringBoot.model.ErrorCodes;
import ru.empolova.MySecondTestAppSpringBoot.model.ErrorMessages;
import ru.empolova.MySecondTestAppSpringBoot.model.Request;
import ru.empolova.MySecondTestAppSpringBoot.model.Response;
import ru.empolova.MySecondTestAppSpringBoot.util.DateTimeUtil;

import java.util.Date;

/**
 * Вся логика обработки request: проверка, расчёт премий,
 * пересылка в Сервис 2 и формирование response.
 */
@Slf4j
@Service
public class FeedbackService {

    private final ValidationService validationService;
    private final ModifyResponseService modifyResponseService;
    private final ModifyRequestService modifySystemNameRequestService;
    private final ModifyRequestService modifySourceRequestService;
    private final SendRequestService sendRequestService;
    private final AnnualBonusService annualBonusService;

    public FeedbackService(ValidationService validationService,
                           @Qualifier("ModifySystemTimeResponseService") ModifyResponseService modifyResponseService,
                           @Qualifier("ModifySystemNameRequestService") ModifyRequestService modifySystemNameRequestService,
                           @Qualifier("ModifySourceRequestService") ModifyRequestService modifySourceRequestService,
                           SendRequestService sendRequestService,
                           AnnualBonusService annualBonusService) {
        this.validationService = validationService;
        this.modifyResponseService = modifyResponseService;
        this.modifySystemNameRequestService = modifySystemNameRequestService;
        this.modifySourceRequestService = modifySourceRequestService;
        this.sendRequestService = sendRequestService;
        this.annualBonusService = annualBonusService;
    }

    public Response process(Request request, BindingResult bindingResult) {
        // момент получения request Сервисом 1 — от него Сервис 2 считает время
        Date receivedTime = new Date();
        Response response = createResponse(request, receivedTime);

        try {
            validationService.isValid(bindingResult);
            validationService.checkUid(request);
            calculateBonuses(request, response);
        } catch (ValidationFailedException e) {
            return setError(response, ErrorCodes.VALIDATION_EXCEPTION, ErrorMessages.VALIDATION, e);
        } catch (UnsupportedCodeException e) {
            return setError(response, ErrorCodes.UNSUPPORTED_EXCEPTION, ErrorMessages.UNSUPPORTED, e);
        } catch (Exception e) {
            return setError(response, ErrorCodes.UNKNOWN_EXCEPTION, ErrorMessages.UNKNOWN, e);
        }

        forwardToService2(request, receivedTime);
        return modifyResponseService.modify(response);
    }

    private Response createResponse(Request request, Date receivedTime) {
        Response response = Response.builder()
                .uid(request.getUid())
                .operationUid(request.getOperationUid())
                .systemTime(DateTimeUtil.getCustomFormat().format(receivedTime))
                .code(Codes.SUCCESS)
                .errorCode(ErrorCodes.EMPTY)
                .errorMessage(ErrorMessages.EMPTY)
                .build();
        log.info("response created: {}", response);
        return response;
    }

    private void calculateBonuses(Request request, Response response) {
        if (request.getPosition() == null || request.getSalary() == null
                || request.getBonus() == null || request.getWorkDays() == null) {
            log.info("position, salary, bonus or workDays not set — bonuses are not calculated");
            return;
        }
        response.setAnnualBonus(annualBonusService.calculate(
                request.getPosition(), request.getSalary(), request.getBonus(), request.getWorkDays()));
        if (request.getPosition().isManager()) {
            response.setQuarterlyBonus(annualBonusService.calculateQuarterlyBonus(
                    request.getPosition(), request.getSalary(), request.getBonus(), request.getWorkDays()));
        }
        log.info("bonuses calculated: {}", response);
    }

    private void forwardToService2(Request request, Date receivedTime) {
        request.setSystemTime(DateTimeUtil.getCustomFormat().format(receivedTime));
        log.info("request systemTime set to Service 1 receive time: {}", request);
        modifySystemNameRequestService.modify(request);
        modifySourceRequestService.modify(request);
        sendRequestService.send(request);
    }

    private Response setError(Response response, ErrorCodes errorCode, ErrorMessages errorMessage, Exception e) {
        log.error("{}: {}", errorCode, e.getMessage());
        response.setCode(Codes.FAILED);
        response.setErrorCode(errorCode);
        response.setErrorMessage(errorMessage);
        log.info("response with error: {}", response);
        return response;
    }
}
