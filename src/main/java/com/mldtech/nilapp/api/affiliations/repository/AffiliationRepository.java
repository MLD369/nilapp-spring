package com.mldtech.nilapp.api.affiliations.repository;

import com.mldtech.nilapp.api.affiliations.model.Affiliation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AffiliationRepository extends JpaRepository<Affiliation, Long> {

    boolean existsByName(String name);

// TODO add so i can have count of entity in affilication and users in afflication
//    // 1. Entities in an Affiliation
//    @Query("SELECT COUNT(e) FROM Entities e WHERE e.affiliation.affiliationId = :affiliationId")
//    long countEntitiesByAffiliationId(@Param("affiliationId") Long affiliationId);
//
//    // 2. Groups in an Affiliation (direct link, or via e.affiliation if groups belong to entities)
//    @Query("SELECT COUNT(g) FROM Group g WHERE g.affiliation.affiliationId = :affiliationId")
//    long countGroupsByAffiliationId(@Param("affiliationId") Long affiliationId);
//
//    // 3. Unique Users across all Entities in an Affiliation
//    @Query("""
//    SELECT COUNT(DISTINCT ue.user.userId)
//    FROM UserEntity ue
//    WHERE ue.entity.affiliation.affiliationId = :affiliationId
//""")
//    long countUsersByAffiliationId(@Param("affiliationId") Long affiliationId);
//
//    @Query("""
//    SELECT e.affiliation.affiliationId,
//           COUNT(DISTINCT e.entityId),
//           COUNT(DISTINCT ue.user.userId)
//    FROM Entities e
//    LEFT JOIN UserEntity ue ON ue.entity.entityId = e.entityId
//    WHERE e.affiliation.affiliationId IN :affiliationIds
//    GROUP BY e.affiliation.affiliationId
//""")
//    List<Object[]> countEntitiesAndUsersByAffiliationIds(@Param("affiliationIds") List<Long> affiliationIds);

    /**
     * Fetches all affiliations belonging to a specific affiliation type, ordered alphabetically.
     *
     * @param affiliationTypeId The ID of the target AffiliationType
     * @return List of matching Affiliation entities
     */
    List<Affiliation> findByAffiliationType_AffiliationTypeIdOrderByNameAsc(Long affiliationTypeId);
}
