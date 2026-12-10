package tn.esprit.autoloc.config;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

/**
 * TP 03 : journalisation centralisée des exceptions de la couche service.
 * L'exception continue sa route : la réponse HTTP reste produite par GlobalExceptionHandler.
 */
@Slf4j
@Aspect
@Component
public class ExceptionHandlingAspect {

    @AfterThrowing(pointcut = "execution(* tn.esprit.autoloc.service.*.*(..))", throwing = "exception")
    public void apresException(JoinPoint joinPoint, Exception exception) {
        log.error("[@AfterThrowing] {} a levé {} : {}", joinPoint.getSignature().toShortString(),
                exception.getClass().getSimpleName(), exception.getMessage());
    }
}
