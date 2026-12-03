package ru.empolova.MySecondTestAppSpringBoot.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import ru.empolova.MySecondTestAppSpringBoot.model.Request;
import ru.empolova.MySecondTestAppSpringBoot.model.Systems;

@Slf4j
@Service
@Qualifier("ModifySystemNameRequestService")
public class ModifySystemNameRequestService implements ModifyRequestService {

    @Override
    public void modify(Request request) {
        // systemName с ЛР3 имеет тип Systems, поэтому Сервис 1 указывает себя как ERP
        request.setSystemName(Systems.ERP);
        log.info("request systemName modified: {}", request);
    }
}
