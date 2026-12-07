//package com.mldtech.nilapp.api.campaign.repository;
//
//
//import org.springframework.data.jpa.repository.Query;
//import org.springframework.data.repository.query.Param;
//
//import java.util.Map;
//
//public interface CampaignRepository extends JpaRepository<Campaign, Long> {
//    // Unique users, entities, and groups that have contributed to a Campaign
//    @Query(value = """
//    SELECT
//        COUNT(DISTINCT user_id)   AS user_count,
//        COUNT(DISTINCT entity_id) AS entity_count,
//        COUNT(DISTINCT group_id)  AS group_count
//    FROM contributions
//    WHERE campaign_id = :campaignId
//      AND contribution_status_id IN (1, 2, 5)
//""", nativeQuery = true)
//    Map<String, Object> getCampaignParticipationCounts(@Param("campaignId") Long campaignId);
//
//    // Enrolled Entities & their Users
//    @Query("""
//    SELECT COUNT(DISTINCT ce.entity.entityId), COUNT(DISTINCT ue.user.userId)
//    FROM CampaignEntity ce
//    LEFT JOIN UserEntity ue ON ue.entity.entityId = ce.entity.entityId
//    WHERE ce.campaign.campaignId = :campaignId
//""")
//    Object[] countEnrolledEntitiesAndUsers(@Param("campaignId") Long campaignId);
//
//    // Enrolled Groups & their Users
//    @Query("""
//    SELECT COUNT(DISTINCT cg.group.groupId), COUNT(DISTINCT ug.user.userId)
//    FROM CampaignGroup cg
//    LEFT JOIN UserGroup ug ON ug.group.groupId = cg.group.groupId
//    WHERE cg.campaign.campaignId = :campaignId
//""")
//    Object[] countEnrolledGroupsAndUsers(@Param("campaignId") Long campaignId);
//}