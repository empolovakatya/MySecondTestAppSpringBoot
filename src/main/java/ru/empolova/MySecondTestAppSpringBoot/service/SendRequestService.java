package ru.empolova.MySecondTestAppSpringBoot.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import ru.empolova.MySecondTestAppSpringBoot.model.Request;

@Slf4j
@Service
public class SendRequestService {

    private static final String SERVICE_2_URL = "http://localhost:8084/feedback";

    private final RestTemplate restTemplate = new RestTemplate();

    public void send(Request request) {
        log.info("send request to Service 2 ({}): {}", SERVICE_2_URL, request);
        try {
            HttpEntity<Request> httpEntity = new HttpEntity<>(request);
            restTemplate.exchange(SERVICE_2_URL,
                    HttpMethod.POST,
                    httpEntity,
                    new ParameterizedTypeReference<String>() {
                    });
            log.info("request successfully sent to Service 2");
        } catch (Exception e) {
            log.error("failed to send request to Service 2: {}", e.getMessage());
        }
    }
}
