package tn.esprit.autoloc.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

/**
 * Aspect d'audit pour tracer les opérations de modification de données
 * 
 * Enregistre toutes les opérations de création, modification et suppression
 * pour des fins d'audit et de conformité
 */
@Aspect
@Component
@Slf4j
public class AuditAspect {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    /**
     * Pointcut pour les opérations de CRÉATION
     */
    @Pointcut("execution(* tn.esprit.autoloc.service..*.create*(..))")
    public void createOperations() {
        // Pointcut declaration
    }

    /**
     * Pointcut pour les opérations de MODIFICATION
     */
    @Pointcut("execution(* tn.esprit.autoloc.service..*.update*(..))")
    public void updateOperations() {
        // Pointcut declaration
    }

    /**
     * Pointcut pour les opérations de SUPPRESSION
     */
    @Pointcut("execution(* tn.esprit.autoloc.service..*.delete*(..))")
    public void deleteOperations() {
        // Pointcut declaration
    }

    /**
     * Pointcut pour les opérations d'AFFECTATION (business logic)
     */
    @Pointcut("execution(* tn.esprit.autoloc.service..*.affecter*(..))")
    public void affectationOperations() {
        // Pointcut declaration
    }

    /**
     * Audit des opérations de CRÉATION
     */
    @AfterReturning(pointcut = "createOperations()", returning = "result")
    public void auditCreate(JoinPoint joinPoint, Object result) {
        String timestamp = LocalDateTime.now().format(FORMATTER);
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();
        
        log.info("╔═══════════════════════════════════════════════════════════════");
        log.info("║ 📝 [AUDIT - CRÉATION] {}", timestamp);
        log.info("║ Service: {}", className);
        log.info("║ Méthode: {}", methodName);
        log.info("║ Action: CRÉATION D'UNE NOUVELLE ENTITÉ");
        
        if (args != null && args.length > 0) {
            log.info("║ Données fournies: {}", formatArguments(args));
        }
        
        if (result != null) {
            log.info("║ Résultat: {} créé avec succès", result.getClass().getSimpleName());
            log.info("║ Détails: {}", formatResult(result));
        }
        
        log.info("║ ✅ OPÉRATION TERMINÉE AVEC SUCCÈS");
        log.info("╚═══════════════════════════════════════════════════════════════");
    }

    /**
     * Audit des opérations de MODIFICATION
     */
    @AfterReturning(pointcut = "updateOperations()", returning = "result")
    public void auditUpdate(JoinPoint joinPoint, Object result) {
        String timestamp = LocalDateTime.now().format(FORMATTER);
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();
        
        log.info("╔═══════════════════════════════════════════════════════════════");
        log.info("║ ✏️  [AUDIT - MODIFICATION] {}", timestamp);
        log.info("║ Service: {}", className);
        log.info("║ Méthode: {}", methodName);
        log.info("║ Action: MODIFICATION D'UNE ENTITÉ EXISTANTE");
        
        if (args != null && args.length > 0) {
            // Premier argument est généralement l'ID
            log.info("║ ID de l'entité: {}", args[0]);
            if (args.length > 1) {
                log.info("║ Nouvelles données: {}", formatArguments(Arrays.copyOfRange(args, 1, args.length)));
            }
        }
        
        if (result != null) {
            log.info("║ Résultat: {} modifié avec succès", result.getClass().getSimpleName());
        }
        
        log.info("║ ✅ OPÉRATION TERMINÉE AVEC SUCCÈS");
        log.info("╚═══════════════════════════════════════════════════════════════");
    }

    /**
     * Audit des opérations de SUPPRESSION
     */
    @AfterReturning(pointcut = "deleteOperations()")
    public void auditDelete(JoinPoint joinPoint) {
        String timestamp = LocalDateTime.now().format(FORMATTER);
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();
        
        log.warn("╔═══════════════════════════════════════════════════════════════");
        log.warn("║ 🗑️  [AUDIT - SUPPRESSION] {}", timestamp);
        log.warn("║ Service: {}", className);
        log.warn("║ Méthode: {}", methodName);
        log.warn("║ Action: SUPPRESSION D'UNE ENTITÉ");
        
        if (args != null && args.length > 0) {
            log.warn("║ ID de l'entité supprimée: {}", args[0]);
        }
        
        log.warn("║ ⚠️  ENTITÉ SUPPRIMÉE DE LA BASE DE DONNÉES");
        log.warn("╚═══════════════════════════════════════════════════════════════");
    }

    /**
     * Audit des opérations d'AFFECTATION (logique métier)
     */
    @AfterReturning(pointcut = "affectationOperations()", returning = "result")
    public void auditAffectation(JoinPoint joinPoint, Object result) {
        String timestamp = LocalDateTime.now().format(FORMATTER);
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();
        
        log.info("╔═══════════════════════════════════════════════════════════════");
        log.info("║ 🔗 [AUDIT - AFFECTATION] {}", timestamp);
        log.info("║ Service: {}", className);
        log.info("║ Méthode: {}", methodName);
        log.info("║ Action: AFFECTATION / ASSOCIATION D'ENTITÉS");
        
        if (args != null && args.length > 0) {
            log.info("║ Paramètres d'affectation: {}", formatArguments(args));
        }
        
        if (result != null) {
            log.info("║ Résultat: Affectation réalisée avec succès");
            log.info("║ Détails: {}", formatResult(result));
        }
        
        log.info("║ ✅ AFFECTATION TERMINÉE AVEC SUCCÈS");
        log.info("╚═══════════════════════════════════════════════════════════════");
    }

    /**
     * Formater les arguments pour un affichage lisible
     */
    private String formatArguments(Object[] args) {
        if (args == null || args.length == 0) {
            return "Aucun";
        }
        
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < args.length; i++) {
            if (i > 0) sb.append(", ");
            
            Object arg = args[i];
            if (arg == null) {
                sb.append("null");
            } else {
                String argString = arg.toString();
                // Limiter la longueur pour éviter les logs trop longs
                if (argString.length() > 100) {
                    sb.append(argString.substring(0, 100)).append("...");
                } else {
                    sb.append(argString);
                }
            }
        }
        return sb.toString();
    }

    /**
     * Formater le résultat pour un affichage lisible
     */
    private String formatResult(Object result) {
        if (result == null) {
            return "null";
        }
        
        String resultString = result.toString();
        if (resultString.length() > 150) {
            return resultString.substring(0, 150) + "...";
        }
        return resultString;
    }
}
