package tn.esprit.autoloc.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

/**
 * Aspect pour la surveillance des performances
 * 
 * Utilise @Around pour mesurer le temps d'exécution des méthodes de service
 * L'advice @Around enveloppe complètement la méthode cible
 */
@Aspect
@Component
@Slf4j
public class PerformanceAspect {

    /**
     * Pointcut ciblant toutes les méthodes des services
     */
    @Pointcut("execution(* tn.esprit.autoloc.service..*ServiceImpl.*(..))")
    public void serviceMethods() {
        // Pointcut declaration
    }

    /**
     * Advice @Around: Enveloppe complètement l'exécution de la méthode
     * 
     * C'est le seul advice qui peut:
     * - Contrôler si la méthode est exécutée (proceed() ou non)
     * - Modifier les paramètres avant l'appel
     * - Modifier la valeur de retour après l'appel
     * - Gérer les exceptions
     * 
     * @param joinPoint Point de jonction avec accès à la méthode cible
     * @return La valeur retournée par la méthode cible
     * @throws Throwable Si la méthode cible lance une exception
     */
    @Around("serviceMethods()")
    public Object measureExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        
        // Enregistrer le temps de début
        long startTime = System.currentTimeMillis();
        
        log.info("⏱️  [PERFORMANCE] Début de mesure: {}.{}", className, methodName);
        
        Object result = null;
        try {
            // Exécuter la méthode cible
            result = joinPoint.proceed();
            
            // Calculer le temps d'exécution
            long executionTime = System.currentTimeMillis() - startTime;
            
            // Logger les performances
            logPerformance(className, methodName, executionTime, true);
            
            return result;
            
        } catch (Throwable throwable) {
            // En cas d'exception, logger quand même le temps
            long executionTime = System.currentTimeMillis() - startTime;
            logPerformance(className, methodName, executionTime, false);
            
            // Re-lancer l'exception pour ne pas casser le flux normal
            throw throwable;
        }
    }

    /**
     * Logger les informations de performance avec un format visuel
     */
    private void logPerformance(String className, String methodName, long executionTime, boolean success) {
        String status = success ? "✅ SUCCÈS" : "❌ ÉCHEC";
        String performanceLevel = getPerformanceLevel(executionTime);
        
        log.info("╔═══════════════════════════════════════════════════════════════");
        log.info("║ ⏱️  [PERFORMANCE] Méthode: {}.{}", className, methodName);
        log.info("║ Temps d'exécution: {} ms", executionTime);
        log.info("║ Niveau de performance: {}", performanceLevel);
        log.info("║ Statut: {}", status);
        log.info("╚═══════════════════════════════════════════════════════════════");
        
        // Warning si la méthode prend trop de temps
        if (executionTime > 1000) {
            log.warn("⚠️  ATTENTION: La méthode {}.{} a pris plus de 1 seconde ({}ms)", 
                    className, methodName, executionTime);
        }
    }

    /**
     * Évaluer le niveau de performance basé sur le temps d'exécution
     */
    private String getPerformanceLevel(long executionTime) {
        if (executionTime < 50) {
            return "🟢 EXCELLENT (< 50ms)";
        } else if (executionTime < 200) {
            return "🟡 BON (< 200ms)";
        } else if (executionTime < 500) {
            return "🟠 ACCEPTABLE (< 500ms)";
        } else if (executionTime < 1000) {
            return "🔴 LENT (< 1s)";
        } else {
            return "⚫ TRÈS LENT (> 1s)";
        }
    }

    /**
     * Pointcut spécifique pour les opérations de base de données (find, save, delete)
     * Ces opérations sont généralement plus lentes
     */
    @Pointcut("execution(* tn.esprit.autoloc.service..*.find*(..)) || " +
              "execution(* tn.esprit.autoloc.service..*.create(..)) || " +
              "execution(* tn.esprit.autoloc.service..*.update(..)) || " +
              "execution(* tn.esprit.autoloc.service..*.delete*(..))")
    public void databaseOperations() {
        // Pointcut declaration
    }

    /**
     * Mesure spéciale pour les opérations DB avec seuil différent
     */
    @Around("databaseOperations()")
    public Object measureDatabaseOperation(ProceedingJoinPoint joinPoint) throws Throwable {
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        
        long startTime = System.currentTimeMillis();
        
        log.debug("💾 [DB OPERATION] Début: {}.{}", className, methodName);
        
        try {
            Object result = joinPoint.proceed();
            long executionTime = System.currentTimeMillis() - startTime;
            
            // Alerte si opération DB trop lente (> 500ms)
            if (executionTime > 500) {
                log.warn("⚠️  [DB SLOW QUERY] {}.{} a pris {}ms - Optimisation recommandée", 
                        className, methodName, executionTime);
            } else {
                log.debug("💾 [DB OPERATION] Terminée en {}ms: {}.{}", 
                        executionTime, className, methodName);
            }
            
            return result;
            
        } catch (Throwable throwable) {
            long executionTime = System.currentTimeMillis() - startTime;
            log.error("❌ [DB OPERATION ERROR] {}.{} a échoué après {}ms", 
                    className, methodName, executionTime);
            throw throwable;
        }
    }
}
