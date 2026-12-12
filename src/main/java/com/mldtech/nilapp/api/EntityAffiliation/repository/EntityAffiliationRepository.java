package com.mldtech.nilapp.api.EntityAffiliation.repository;

import com.mldtech.nilapp.api.EntityAffiliation.model.EntityAffiliation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EntityAffiliationRepository extends JpaRepository<EntityAffiliation, Long> {

    List<EntityAffiliation> findByEntities_EntityId(Long entityId);

    List<EntityAffiliation> findByAffiliation_AffiliationId(Long affiliationId);

    /**
     * Checks whether a specific affiliation is already linked to the given entity
     * to prevent duplicate join-table rows during bulk assignment.
     *
     * @param entityId      The ID of the target entity
     * @param affiliationId The ID of the affiliation to check
     * @return true if the relationship already exists, false otherwise
     */
    boolean existsByEntities_EntityIdAndAffiliation_AffiliationId(Long entityId, Long affiliationId);

    void deleteByEntities_EntityIdAndAffiliation_AffiliationId(Long entityId, Long affiliationId);

}
