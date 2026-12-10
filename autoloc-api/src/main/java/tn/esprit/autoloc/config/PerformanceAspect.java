package tn.esprit.autoloc.config;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** TP 02 : mesure du temps d'exécution des méthodes de la couche service. */
@Slf4j
@Aspect
@Component
public class PerformanceAspect {

    private final long seuilEnMs;

    public PerformanceAspect(@Value("${autoloc.aop.seuil-lent-ms:1000}") long seuilEnMs) {
        this.seuilEnMs = seuilEnMs;
    }

    @Around("execution(* tn.esprit.autoloc.service.*.*(..))")
    public Object mesurerTemps(ProceedingJoinPoint joinPoint) throws Throwable {
        long debut = System.nanoTime();
        try {
            return joinPoint.proceed();
        } finally {
            long duree = (System.nanoTime() - debut) / 1_000_000;
            String methode = joinPoint.getSignature().toShortString();
            log.info("[@Around] {} exécutée en {} ms", methode, duree);
            if (duree > seuilEnMs) {
                log.warn("[@Around] Méthode lente : {} a dépassé {} ms ({} ms)", methode, seuilEnMs, duree);
            }
        }
    }
}
