package tn.esprit.autoloc.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * Aspect pour la journalisation (logging) des méthodes de service
 * 
 * Ce aspect intercepte les méthodes des services et ajoute des logs:
 * - @Before: Avant l'exécution de la méthode
 * - @After: Après l'exécution de la méthode (success ou exception)
 * - @AfterReturning: Après un retour réussi
 * - @AfterThrowing: Après le lancement d'une exception
 */
@Aspect
@Component
@Slf4j
public class LoggingAspect {

    /**
     * Pointcut qui cible toutes les méthodes des classes de service
     * Pattern: execution(* package..*ServiceImpl.*(..))
     * - * : n'importe quel type de retour
     * - tn.esprit.autoloc.service..* : tous les packages sous service
     * - *ServiceImpl : toutes les classes finissant par ServiceImpl
     * - * : n'importe quelle méthode
     * - (..) : n'importe quels paramètres
     */
    @Pointcut("execution(* tn.esprit.autoloc.service..*ServiceImpl.*(..))")
    public void serviceMethods() {
        // Pointcut declaration - no implementation needed
    }

    /**
     * Advice @Before: Exécuté AVANT l'appel de la méthode
     * Utile pour: validation, logging des entrées, préparation
     */
    @Before("serviceMethods()")
    public void logBefore(JoinPoint joinPoint) {
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();
        
        log.info("╔═══════════════════════════════════════════════════════════════");
        log.info("║ [BEFORE] Exécution de la méthode: {}.{}", className, methodName);
        
        if (args != null && args.length > 0) {
            log.info("║ Paramètres: {}", Arrays.toString(args));
        } else {
            log.info("║ Paramètres: Aucun");
        }
        log.info("╚═══════════════════════════════════════════════════════════════");
    }

    /**
     * Advice @After: Exécuté APRÈS l'appel de la méthode (finally)
     * S'exécute que la méthode réussisse ou échoue
     */
    @After("serviceMethods()")
    public void logAfter(JoinPoint joinPoint) {
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        
        log.info("╔═══════════════════════════════════════════════════════════════");
        log.info("║ [AFTER] Fin de la méthode: {}.{}", className, methodName);
        log.info("╚═══════════════════════════════════════════════════════════════");
    }

    /**
     * Advice @AfterReturning: Exécuté APRÈS un retour réussi
     * Accès à la valeur de retour via le paramètre 'returning'
     */
    @AfterReturning(pointcut = "serviceMethods()", returning = "result")
    public void logAfterReturning(JoinPoint joinPoint, Object result) {
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        
        log.info("╔═══════════════════════════════════════════════════════════════");
        log.info("║ [AFTER RETURNING] Retour réussi de: {}.{}", className, methodName);
        
        if (result != null) {
            String resultType = result.getClass().getSimpleName();
            log.info("║ Type de retour: {}", resultType);
            
            // Afficher un aperçu de la valeur retournée
            String resultPreview = result.toString();
            if (resultPreview.length() > 200) {
                resultPreview = resultPreview.substring(0, 200) + "...";
            }
            log.info("║ Valeur retournée: {}", resultPreview);
        } else {
            log.info("║ Valeur retournée: null");
        }
        log.info("╚═══════════════════════════════════════════════════════════════");
    }

    /**
     * Advice @AfterThrowing: Exécuté APRÈS le lancement d'une exception
     * Permet de logger les erreurs de manière centralisée
     */
    @AfterThrowing(pointcut = "serviceMethods()", throwing = "exception")
    public void logAfterThrowing(JoinPoint joinPoint, Throwable exception) {
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();
        
        log.error("╔═══════════════════════════════════════════════════════════════");
        log.error("║ [AFTER THROWING] Exception dans: {}.{}", className, methodName);
        log.error("║ Type d'exception: {}", exception.getClass().getSimpleName());
        log.error("║ Message: {}", exception.getMessage());
        
        if (args != null && args.length > 0) {
            log.error("║ Paramètres qui ont causé l'erreur: {}", Arrays.toString(args));
        }
        
        log.error("╚═══════════════════════════════════════════════════════════════");
    }
}
