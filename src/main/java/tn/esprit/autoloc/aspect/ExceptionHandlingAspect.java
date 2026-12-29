package tn.esprit.autoloc.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

/**
 * Aspect pour la gestion centralisée des exceptions
 * 
 * Intercepte toutes les exceptions lancées par les services et:
 * - Log les détails de l'erreur
 * - Fournit un contexte complet (méthode, paramètres, stack trace)
 * - Peut envoyer des alertes (email, SMS, etc.) en cas d'erreurs critiques
 */
@Aspect
@Component
@Slf4j
public class ExceptionHandlingAspect {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss.SSS");

    /**
     * Intercepte toutes les exceptions lancées par les services
     * 
     * @AfterThrowing permet de capturer l'exception sans l'empêcher de se propager
     * L'exception continue son chemin normal après le logging
     */
    @AfterThrowing(
            pointcut = "execution(* tn.esprit.autoloc.service..*ServiceImpl.*(..))",
            throwing = "exception"
    )
    public void handleException(JoinPoint joinPoint, Throwable exception) {
        String timestamp = LocalDateTime.now().format(FORMATTER);
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();
        
        // Déterminer la sévérité de l'exception
        String severity = determineSeverity(exception);
        
        log.error("╔═══════════════════════════════════════════════════════════════");
        log.error("║ ❌ [EXCEPTION] {} - {}", severity, timestamp);
        log.error("║ Service: {}", className);
        log.error("║ Méthode: {}", methodName);
        log.error("║ ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        log.error("║ Type d'exception: {}", exception.getClass().getName());
        log.error("║ Message: {}", exception.getMessage());
        log.error("║ ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        
        // Logger les paramètres qui ont causé l'erreur
        if (args != null && args.length > 0) {
            log.error("║ Paramètres ayant causé l'erreur:");
            for (int i = 0; i < args.length; i++) {
                String argValue = args[i] != null ? args[i].toString() : "null";
                if (argValue.length() > 100) {
                    argValue = argValue.substring(0, 100) + "...";
                }
                log.error("║   [{}] {}", i, argValue);
            }
        } else {
            log.error("║ Paramètres: Aucun");
        }
        
        log.error("║ ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        
        // Logger la cause racine si elle existe
        if (exception.getCause() != null) {
            log.error("║ Cause racine: {}", exception.getCause().getClass().getName());
            log.error("║ Message de la cause: {}", exception.getCause().getMessage());
            log.error("║ ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        }
        
        // Logger les premières lignes de la stack trace
        log.error("║ Stack trace (premières lignes):");
        StackTraceElement[] stackTrace = exception.getStackTrace();
        int linesToShow = Math.min(5, stackTrace.length);
        for (int i = 0; i < linesToShow; i++) {
            log.error("║   at {}", stackTrace[i].toString());
        }
        if (stackTrace.length > linesToShow) {
            log.error("║   ... {} lignes supplémentaires", stackTrace.length - linesToShow);
        }
        
        log.error("╚═══════════════════════════════════════════════════════════════");
        
        // Actions spécifiques selon le type d'exception
        handleSpecificException(exception, className, methodName);
    }

    /**
     * Déterminer la sévérité de l'exception
     */
    private String determineSeverity(Throwable exception) {
        String exceptionName = exception.getClass().getSimpleName();
        
        // Exceptions critiques
        if (exceptionName.contains("NullPointer") || 
            exceptionName.contains("IllegalState") ||
            exceptionName.contains("SQLException") ||
            exceptionName.contains("DataAccess")) {
            return "🔴 CRITIQUE";
        }
        
        // Exceptions d'entité non trouvée (moins grave)
        if (exceptionName.contains("NotFound") || 
            exceptionName.contains("EntityNotFound")) {
            return "🟡 ATTENTION";
        }
        
        // Exceptions de validation
        if (exceptionName.contains("Validation") || 
            exceptionName.contains("Constraint") ||
            exceptionName.contains("IllegalArgument")) {
            return "🟠 VALIDATION";
        }
        
        // Autres exceptions
        return "⚫ ERREUR";
    }

    /**
     * Gestion spécifique selon le type d'exception
     */
    private void handleSpecificException(Throwable exception, String className, String methodName) {
        String exceptionName = exception.getClass().getSimpleName();
        
        // EntityNotFoundException
        if (exceptionName.contains("NotFound") || exceptionName.contains("EntityNotFound")) {
            log.warn("💡 Suggestion: Vérifiez que l'entité existe dans la base de données");
            log.warn("💡 Méthode concernée: {}.{}", className, methodName);
        }
        
        // NullPointerException
        else if (exceptionName.contains("NullPointer")) {
            log.error("🚨 ALERTE: NullPointerException détectée!");
            log.error("🚨 Cela indique probablement une vérification null manquante");
            log.error("🚨 Service: {}.{}", className, methodName);
            // En production, vous pourriez envoyer une alerte email/SMS ici
        }
        
        // SQLException ou DataAccessException
        else if (exceptionName.contains("SQL") || exceptionName.contains("DataAccess")) {
            log.error("🚨 ALERTE BASE DE DONNÉES: Problème d'accès aux données");
            log.error("🚨 Vérifiez la connexion DB et les requêtes SQL");
            log.error("🚨 Service: {}.{}", className, methodName);
            // En production, alerter l'équipe DevOps
        }
        
        // ConstraintViolationException
        else if (exceptionName.contains("Constraint")) {
            log.warn("💡 Violation de contrainte: Les données ne respectent pas les règles de validation");
            log.warn("💡 Vérifiez les annotations @Valid et les contraintes JPA");
        }
        
        // IllegalArgumentException
        else if (exceptionName.contains("IllegalArgument")) {
            log.warn("💡 Argument invalide: Les paramètres fournis ne sont pas valides");
            log.warn("💡 Méthode: {}.{}", className, methodName);
        }
    }

    /**
     * Intercepte spécifiquement les RuntimeException (cas les plus graves)
     */
    @AfterThrowing(
            pointcut = "execution(* tn.esprit.autoloc.service..*ServiceImpl.*(..))",
            throwing = "exception"
    )
    public void handleRuntimeException(JoinPoint joinPoint, RuntimeException exception) {
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        
        // Log spécial pour RuntimeException
        log.error("⚠️⚠️⚠️ RUNTIME EXCEPTION NON CONTRÔLÉE ⚠️⚠️⚠️");
        log.error("Cette exception n'était pas prévue dans le flux normal du programme");
        log.error("Service: {}.{}", className, methodName);
        log.error("Type: {}", exception.getClass().getName());
        
        // En production: alerter l'équipe de développement
        // sendAlertToDevTeam(className, methodName, exception);
    }
}
