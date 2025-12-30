package com.adaptivelearning.users.repository;

import com.adaptivelearning.models.entity.ChildProfile;
import com.adaptivelearning.models.entity.ParentalConsent;
import com.adaptivelearning.models.enums.ConsentType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository for managing parental consent records
 */
@Repository
public interface ParentalConsentRepository extends JpaRepository<ParentalConsent, Long> {
    
    /**
     * Find active (non-revoked) consent for a child and consent type
     */
    Optional<ParentalConsent> findByChildAndConsentTypeAndRevokedFalse(ChildProfile child, ConsentType consentType);
    
    /**
     * Find all active consents for a child
     */
    List<ParentalConsent> findByChildAndRevokedFalse(ChildProfile child);
    
    /**
     * Find all consents for a child ordered by creation date
     */
    List<ParentalConsent> findByChildOrderByCreatedAtDesc(ChildProfile child);
    
    /**
     * Find consents expiring within a date range
     */
    List<ParentalConsent> findByExpiryDateBetweenAndRevokedFalse(LocalDateTime start, LocalDateTime end);
    
    /**
     * Find expired consents that haven't been revoked yet
     */
    List<ParentalConsent> findByExpiryDateBeforeAndRevokedFalse(LocalDateTime date);
    
    /**
     * Find consents by parent email
     */
    List<ParentalConsent> findByParentEmailOrderByCreatedAtDesc(String parentEmail);
    
    /**
     * Count active consents for a child
     */
    @Query("SELECT COUNT(pc) FROM ParentalConsent pc WHERE pc.child = :child AND pc.revoked = false AND pc.consentGiven = true")
    long countActiveConsents(@Param("child") ChildProfile child);
    
    /**
     * Check if valid consent exists for child and consent type
     */
    @Query("SELECT COUNT(pc) > 0 FROM ParentalConsent pc WHERE pc.child = :child AND pc.consentType = :consentType " +
           "AND pc.revoked = false AND pc.consentGiven = true AND (pc.expiryDate IS NULL OR pc.expiryDate > :now)")
    boolean hasValidConsent(@Param("child") ChildProfile child, @Param("consentType") ConsentType consentType, @Param("now") LocalDateTime now);
    
    /**
     * Find all consents that need renewal (expiring soon)
     */
    @Query("SELECT pc FROM ParentalConsent pc WHERE pc.expiryDate BETWEEN :start AND :end " +
           "AND pc.revoked = false AND pc.consentGiven = true")
    List<ParentalConsent> findConsentsNeedingRenewal(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}