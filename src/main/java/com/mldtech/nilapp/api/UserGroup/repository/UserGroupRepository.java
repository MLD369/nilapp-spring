package com.mldtech.nilapp.api.UserGroup.repository;

import com.mldtech.nilapp.api.UserGroup.model.UserGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface UserGroupRepository extends JpaRepository<UserGroup, Long> {
//    List<UserGroup> findByUserGroupUserId(Long userId);
    List<UserGroup> findByUser_UserId(Long userId);

    @Query("SELECT ug FROM UserGroup ug WHERE ug.user.userId = :userId AND ug.group.groupId = :groupId AND ug.leftAt IS NULL")
    UserGroup findActiveMembership(Long userId, Long groupId);

    @Query("SELECT COUNT(DISTINCT ue.user.userId) FROM UserEntity ue WHERE ue.entity.entityId = :entityId")
    long countUsersByEntityId(@Param("entityId") Long entityId);

    @Query("SELECT COUNT(DISTINCT ug.user.userId) FROM UserGroup ug WHERE ug.group.groupId = :groupId AND ug.leftAt IS NULL")
    long countActiveUsersByGroupId(@Param("groupId") Long groupId);

    @Query("""
        SELECT ug.group.groupId, COUNT(DISTINCT ug.user.userId)
        FROM UserGroup ug
        WHERE ug.group.groupId IN :groupIds
          AND ug.leftAt IS NULL
        GROUP BY ug.group.groupId
    """)
    List<Object[]> countActiveUsersByGroupIds(@Param("groupIds") List<Long> groupIds);

    boolean existsByUser_UserIdAndGroup_GroupIdAndLeftAtIsNull(Long userId, Long groupId);
}

