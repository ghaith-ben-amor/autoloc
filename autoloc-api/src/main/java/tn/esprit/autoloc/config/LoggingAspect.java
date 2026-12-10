package tn.esprit.autoloc.config;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/** TP 01 : journalisation des méthodes de la couche service. */
@Slf4j
@Aspect
@Component
public class LoggingAspect {

    @Before("execution(* tn.esprit.autoloc.service.*.*(..))")
    public void avantMethode(JoinPoint joinPoint) {
        log.info("[@Before] Appel de {} avec les paramètres {}",
                joinPoint.getSignature().toShortString(), Arrays.toString(joinPoint.getArgs()));
    }

    @After("execution(* tn.esprit.autoloc.service.*.*(..))")
    public void apresMethode(JoinPoint joinPoint) {
        log.info("[@After] Fin d'exécution de {}", joinPoint.getSignature().toShortString());
    }

    @AfterReturning(pointcut = "execution(* tn.esprit.autoloc.service.*.*(..))", returning = "resultat")
    public void apresRetour(JoinPoint joinPoint, Object resultat) {
        log.info("[@AfterReturning] {} a retourné {}", joinPoint.getSignature().toShortString(), resultat);
    }
}
