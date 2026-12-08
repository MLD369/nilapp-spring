package com.mldtech.nilapp.api.UserEntity.repository;


import com.mldtech.nilapp.api.UserEntity.model.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface UserEntityRepository extends JpaRepository<UserEntity, Long> {
    List<UserEntity> findByUserUserId(Long userId);

    boolean existsByUserUserIdAndEntityEntityId(Long userId, Long entityId);

    void deleteByUserUserIdAndEntityEntityId(Long userId, Long entityId);
    List<UserEntity> findByUser_UserId(Long userId);
    @Query("SELECT ue FROM UserEntity ue WHERE ue.user.userId = :userId AND ue.entity.entityId = :entityId AND ue.leftAt IS NULL")
    UserEntity findActiveMembership(Long userId, Long entityId);

    @Query("SELECT COUNT(DISTINCT ue.user.userId) FROM UserEntity ue WHERE ue.entity.entityId = :entityId")
    long countUsersByEntityId(@Param("entityId") Long entityId);

    @Query("SELECT COUNT(DISTINCT ue.user.userId) FROM UserEntity ue WHERE ue.entity.entityId = :entityId AND ue.leftAt IS NULL")
    long countActiveUsersByEntityId(@Param("entityId") Long entityId);


    @Query("""
        SELECT ue.entity.entityId, COUNT(DISTINCT ue.user.userId)
        FROM UserEntity ue
        WHERE ue.entity.entityId IN :entityIds
          AND ue.leftAt IS NULL
        GROUP BY ue.entity.entityId
    """)
    List<Object[]> countActiveUsersByEntityIds(@Param("entityIds") List<Long> entityIds);

    boolean existsByUser_UserIdAndEntity_EntityIdAndLeftAtIsNull(Long userId, Long entityId);

}

