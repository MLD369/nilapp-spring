package com.mldtech.nilapp.api.GroupEntity.repository;

import com.mldtech.nilapp.api.GroupEntity.model.GroupEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GroupEntityRepository extends JpaRepository<GroupEntity, Long> {
    List<GroupEntity> findByGroup_GroupId(Long groupId);

    /**
     * Checks whether a link between the given group and entity already exists
     * to prevent violating the unique constraint on (group_id, entity_id).
     *
     * @param groupId  The ID of the group
     * @param entityId The ID of the entity
     * @return true if the link already exists
     */
    boolean existsByGroup_GroupIdAndEntities_EntityId(Long groupId, Long entityId);

    /**
     * Fetches all GroupEntity join records associated with a specific entity ID.
     *
     * @param entityId The ID of the target entity
     * @return List of GroupEntity links for that entity
     */
    List<GroupEntity> findByEntities_EntityId(Long entityId);
}

