package com.mldtech.nilapp.api.users.service;


//import com.mldtech.nilapp.api.friend.model.Friend;
//import com.mldtech.nilapp.api.friend.repository.FriendRepository;
//import com.mldtech.nilapp.api.repository.UserAchievement.UserAchievementRepository;
//import com.mldtech.nilapp.api.repository.UserEntity.UserEntityRepository;
//import com.mldtech.nilapp.api.repository.UserGoal.UserGoalRepository;
//import com.mldtech.nilapp.api.users.children.UserGoalHistory.repository.UserGoalHistoryRepository;
//import com.mldtech.nilapp.api.repository.UserGroup.UserGroupRepository;
//import com.mldtech.nilapp.api.users.dto.UserProfileResponse;
import com.mldtech.nilapp.api.contributions.dto.ContributionSummaryDTO;
import com.mldtech.nilapp.api.contributions.dto.EntityContributionDTO;
import com.mldtech.nilapp.api.contributions.dto.GroupContributionDTO;
import com.mldtech.nilapp.api.contributions.model.Contribution;
import com.mldtech.nilapp.api.contributions.repository.ContributionRepository;
import com.mldtech.nilapp.api.daily_stat.model.DailyStat;
import com.mldtech.nilapp.api.daily_stat.repository.DailyStatRepository;
import com.mldtech.nilapp.api.EntityAchievement.repository.EntityAchievementRepository;
import com.mldtech.nilapp.api.entities.service.EntityService;
import com.mldtech.nilapp.api.entitystat.repository.EntityStatsRepository;
import com.mldtech.nilapp.api.friend.repository.FriendRepository;
import com.mldtech.nilapp.api.GoalInstances.model.GoalInstance;
import com.mldtech.nilapp.api.GoalInstances.repository.GoalInstanceRepository;
import com.mldtech.nilapp.api.GroupAchievement.repository.GroupAchievementRepository;
import com.mldtech.nilapp.api.group.service.GroupService;
import com.mldtech.nilapp.api.groupstat.repository.GroupStatsRepository;
import com.mldtech.nilapp.api.UserAchievement.repository.UserAchievementRepository;
import com.mldtech.nilapp.api.UserGoal.model.UserGoal;
import com.mldtech.nilapp.api.UserGoal.repository.UserGoalRepository;
import com.mldtech.nilapp.api.users.dto.*;
import com.mldtech.nilapp.api.users.repository.UserRepository;
import com.mldtech.nilapp.helper.CustomResponse;
import com.mldtech.nilapp.helper.Helper;
import jakarta.persistence.EntityNotFoundException;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.mldtech.nilapp.helper.AppConstants.*;

@Service
@RequiredArgsConstructor
public class UserService {

    private final EntityService entityService;
    private final GroupService groupService;

    private final UserRepository userRepository;
    private final ContributionRepository contributionRepository;

//    private final UserEntityRepository userEntityRepository;
//    private final UserGroupRepository userGroupRepository;
    private final UserAchievementRepository userAchievementRepository;
    private final EntityAchievementRepository entityAchievementRepository;
    private final GroupAchievementRepository groupAchievementRepository;
    private final UserGoalRepository userGoalRepository;
    private final GoalInstanceRepository goalInstanceRepository;
//    private final UserGoalHistoryRepository userGoalHistoryRepository;
    private final FriendRepository friendRepository;
    private final GroupStatsRepository groupStatsRepository;
    private final EntityStatsRepository entityStatsRepository;
    private final DailyStatRepository dailyStatRepository;
    Helper helper = new Helper();

    // TODO move to constants

//    @Transactional   /// TODO change this to the right way with dtos
//    public UserProfileResponse getUserProfile(Long userId) {
//
//        var user = userRepository.findById(userId)
//                .orElseThrow(() -> new RuntimeException("User not found"));
//
////        var entities = userEntityRepository.findByUserEntitiesByUserId(userId)
////                .stream()
////                .map(ue -> ue.getEntity().getEntityId())
////                .toList();
////
////        var groups = userGroupRepository.findByUserGroupUserId(userId)
////                .stream()
////                .map(ug -> ug.getGroup().getGroupId())
////                .toList();
////
////        var achievements = userAchievementRepository.findByUserUserId(userId)
////                .stream()
////                .map(ua -> ua.getAchievement().getAchievementId())
////                .toList();
////
////        var activeGoals = userGoalRepository.findByUserUserIdAndIsActiveTrue(userId);
////
////        var goalHistory = userGoalHistoryRepository.findByUserUserId(userId);
////
////        var friends = friendRepository.findByFriendUserId(userId)
////                .username(user.getUsername())
////                .email(user.getEmail())
////                .entityIds(entities)
////                .stream()
////                .map(Friend::getId)
////                .toList();
//
//        return UserProfileResponse.builder()
//                .userId(userId)
//                .username(user.getUsername())
//                .email(user.getEmail())
//                .totalLifetimeCoins(user.getTotalLifetimeCoins())
//                .groups(user.getUserGroups().stream().toList())
//                .achievements(user.getUserAchievements().stream().toList())
//                .goals(user.getUserGoals().stream().toList())
////                .goalHistory(user.getUserGoalHistories().stream().toList())
//                .entities(user.getUserEntities().stream().toList())
//                .contributions(user.getContributions().stream().toList())
//                .dailyStats(user.getDailyStats().stream().toList())
//                .friends(user.getUserFriends().stream().toList())
//                .build();
//    }
public CustomResponse<UserProfileResponse> getUserProfile(Long userId) {

    var user = userRepository.findById(userId)
            .orElse(null);

    if (user == null) {
        return new CustomResponse<>(
                "User not found",
                HttpStatus.BAD_REQUEST,
                "400"
        );
    }

    UserProfileResponse profile = UserProfileResponse.builder()
            .userId(userId)
            .username(user.getUsername())
            .email(user.getEmail())
            .totalLifetimeCoins(user.getTotalLifetimeCoins())

            .groups(
                    user.getUserGroups().stream()
                            .filter(ug -> ug.getLeftAt() == null)
                            .map(ug -> GroupDTO.builder()
                                    .groupId(ug.getGroup().getGroupId())
                                    .name(ug.getGroup().getName())
                                    .build()
                            )
                            .toList()
            )

            .achievements(
                    user.getUserAchievements().stream()
                            .map(ua -> AchievementDTO.builder()
                                    .achievementId(ua.getAchievement().getAchievementId())
                                    .achievementName(ua.getAchievement().getAchievement())
                                    .description(ua.getAchievement().getDescription())
                                    .badge(ua.getAchievement().getBadge())
                                    .build()
                            )
                            .toList()
            )

            .goals(
                    user.getUserGoals().stream()
                            .filter(g -> g.getLeftAt() == null)
                            .map(g -> {
                                var instance = g.getGoalInstance();

                                Long actualGoalId = (instance != null && instance.getGoal() != null)
                                        ? instance.getGoal().getGoalId()
                                        : null;

                                String goalName = (instance != null && instance.getGoal() != null)
                                        ? instance.getGoal().getGoal()
                                        : null;

                                String entityName = (instance != null && instance.getEntity() != null)
                                        ? instance.getEntity().getName()
                                        : null;

                                String groupName = (instance != null && instance.getGroup() != null)
                                        ? instance.getGroup().getName()
                                        : null;

                                return GoalDTO.builder()
                                        .goalId(actualGoalId)
                                        .userGoalId(g.getUserGoalId())
                                        .goalName(goalName)
                                        .entityName(entityName)
                                        .groupName(groupName)
                                        .isActive(g.getIsActive())
                                        .build();
                            })
                            .toList()
            )

            .entities(
                    user.getUserEntities().stream()
                            .filter(ue -> ue.getLeftAt() == null)
                            .map(ue -> EntityDTO.builder()
                                    .entityId(ue.getEntity().getEntityId())
                                    .name(ue.getEntity().getName())
                                    .abbreviation(ue.getEntity().getAbbreviation())
                                    .build()
                            )
                            .toList()
            )

            .friends(
                    user.getUserFriends().stream()
                            .map(f -> FriendDTO.builder()
                                    .friendId(f.getFriend().getUserId())
                                    .friendUsername(f.getFriend().getUsername())
                                    .statusId(f.getFriendStatus().getFriendStatusId())
                                    .status(f.getFriendStatus().getStatus())
                                    .statusDescription(f.getFriendStatus().getDescription())
                                    .build()
                            )
                            .toList()
            )

            .build();

    return new CustomResponse<>(
            profile,
            HttpStatus.OK,
            "200"
    );
}

//    public UserProfileResponse getUserAchievements(Long userId) {
//
//        var user = userRepository.findById(userId)
//                .orElseThrow(() -> new RuntimeException("User not found"));
//
//        Map<String, AchievementDTO> compiled = new LinkedHashMap<>();
//
//        // =====================================================
//        // 1. USER ACHIEVEMENTS
//        // =====================================================
//        var userAchievements = userAchievementRepository.findByUser_UserId(userId);
//
//        for (var ua : userAchievements) {
//
//            var achievement = ua.getAchievement();
//
//            String key = "USER-" + achievement.getAchievementId();
//
//            AchievementDTO dto = compiled.computeIfAbsent(key, k ->
//                    AchievementDTO.builder()
//                            .achievementId(achievement.getAchievementId())
//                            .achievementName(achievement.getAchievement())
//                            .description(achievement.getDescription())
//                            .badge(achievement.getBadge())
//                            .timesEarned(0L)
//                            .entityName(null)
//                            .groupName(null)
//                            .earnedAt(ua.getEarnedAt())
//                            .lastEarnedAt(ua.getEarnedAt())
//                            .build()
//            );
//
//            dto.setTimesEarned(dto.getTimesEarned() + 1);
//
//            updateDates(dto, ua.getEarnedAt());
//        }
//
//        // =====================================================
//        // 2. ENTITY ACHIEVEMENTS
//        // =====================================================
//        Set<Long> processedEntityAchievements = new HashSet<>();
//
//        for (var ue : user.getUserEntities()) {
//
//            var entity = ue.getEntity();
//
//            var entityAchievements =
//                    entityAchievementRepository.findByEntity_EntityId(entity.getEntityId());
//
//            for (var ea : entityAchievements) {
//
//                // prevents duplicate rows
//                if (!processedEntityAchievements.add(ea.getEntityAchievementId())) {
//                    continue;
//                }
//
//                var achievement = ea.getAchievement();
//
//                String key =
//                        "ENTITY-" +
//                                achievement.getAchievementId() +
//                                "-" +
//                                entity.getEntityId();
//
//                AchievementDTO dto = compiled.computeIfAbsent(key, k ->
//                        AchievementDTO.builder()
//                                .achievementId(achievement.getAchievementId())
//                                .achievementName(achievement.getAchievement())
//                                .description(achievement.getDescription())
//                                .badge(achievement.getBadge())
//                                .timesEarned(0L)
//                                .entityName(entity.getName())
//                                .groupName(null)
//                                .earnedAt(ea.getEarnedAt())
//                                .lastEarnedAt(ea.getEarnedAt())
//                                .build()
//                );
//
//                dto.setTimesEarned(dto.getTimesEarned() + 1);
//
//                updateDates(dto, ea.getEarnedAt());
//            }
//        }
//
//        // =====================================================
//        // 3. GROUP ACHIEVEMENTS
//        // =====================================================
//        Set<Long> processedGroupAchievements = new HashSet<>();
//
//        for (var ug : user.getUserGroups()) {
//
//            var group = ug.getGroup();
//
//            var groupAchievements =
//                    groupAchievementRepository.findByGroup_GroupId(group.getGroupId());
//
//            for (var ga : groupAchievements) {
//
//                // prevents duplicate rows
//                if (!processedGroupAchievements.add(ga.getGroupAchievementsId())) {
//                    continue;
//                }
//
//                var achievement = ga.getAchievement();
//
//                String key =
//                        "GROUP-" +
//                                achievement.getAchievementId() +
//                                "-" +
//                                group.getGroupId();
//
//                AchievementDTO dto = compiled.computeIfAbsent(key, k ->
//                        AchievementDTO.builder()
//                                .achievementId(achievement.getAchievementId())
//                                .achievementName(achievement.getAchievement())
//                                .description(achievement.getDescription())
//                                .badge(achievement.getBadge())
//                                .timesEarned(0L)
//                                .entityName(null)
//                                .groupName(group.getName())
//                                .earnedAt(ga.getEarnedAt())
//                                .lastEarnedAt(ga.getEarnedAt())
//                                .build()
//                );
//
//                dto.setTimesEarned(dto.getTimesEarned() + 1);
//
//                updateDates(dto, ga.getEarnedAt());
//            }
//        }
//
//        return UserProfileResponse.builder()
//                .userId(userId)
//                .username(user.getUsername())
//                .achievements(new ArrayList<>(compiled.values()))
//                .build();
//    }

    @Transactional
    public UserProfileResponse getUserAchievements(Long userId) {

        var user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Map<String, AchievementDTO> compiled = new LinkedHashMap<>();

        // =====================================================
        // 1. INDIVIDUAL USER ACHIEVEMENTS
        // =====================================================
        var userAchievements = userAchievementRepository.findByUser_UserId(userId);

        for (var ua : userAchievements) {
            var achievement = ua.getAchievement();
            String key = "USER-" + achievement.getAchievementId();

            AchievementDTO dto = compiled.computeIfAbsent(key, k ->
                    AchievementDTO.builder()
                            .achievementId(achievement.getAchievementId())
                            .achievementName(achievement.getAchievement())
                            .description(achievement.getDescription())
                            .badge(achievement.getBadge())
                            .timesEarned(0L)
                            .entityName(null)
                            .groupName(null)
                            .earnedAt(ua.getEarnedAt())
                            .lastEarnedAt(ua.getEarnedAt())
                            .build()
            );

            dto.setTimesEarned(dto.getTimesEarned() + 1);
            updateDates(dto, ua.getEarnedAt());
        }

        // =====================================================
        // 2. ENTITY ACHIEVEMENTS (Financial Contribution Verified)
        // =====================================================
        Set<Long> processedEntityAchievements = new HashSet<>();

        for (var ue : user.getUserEntities()) {
            var entity = ue.getEntity();
            if (entity == null) continue;

            var entityAchievements = entityAchievementRepository.findByEntity_EntityId(entity.getEntityId());

            for (var ea : entityAchievements) {
                // 1. Identify what the minimum coin threshold rule is
                int minCoinsRequired = (ea.getMinCoinsRequired() != null) ? ea.getMinCoinsRequired() : 1;

                // 2. Query the actual sum of coins this specific user contributed to this entity
                long coinsContributed = entityStatsRepository.sumCoinsByUserAndEntity(userId, entity.getEntityId());

                // 3. Financial Gate
                if (coinsContributed < minCoinsRequired) {
                    continue;
                }

                // 4. Duplicate Gate
                if (!processedEntityAchievements.add(ea.getEntityAchievementId())) {
                    continue;
                }

                var achievement = ea.getAchievement();
                String key = "ENTITY-" + achievement.getAchievementId() + "-" + entity.getEntityId();
                AchievementDTO dto = compiled.computeIfAbsent(key, k ->
                AchievementDTO.builder()
                        .achievementId(achievement.getAchievementId())
                        .achievementName(achievement.getAchievement())
                        .description(achievement.getDescription())
                        .badge(achievement.getBadge())
                        .timesEarned(0L)
                        .entityName(entity.getName())
                        .groupName(null)
                        .earnedAt(ea.getEarnedAt())
                        .lastEarnedAt(ea.getEarnedAt())
                        .build()
                );

                // 7. NOW DTO EXISTS AND CAN SAFELY BE UPDATED
                dto.setTimesEarned(dto.getTimesEarned() + 1);
                updateDates(dto, ea.getEarnedAt());
            }
        }


        // =====================================================
        // 3. GROUP ACHIEVEMENTS (Financial Contribution Verified)
        // =====================================================
        Set<Long> processedGroupAchievements = new HashSet<>();

        for (var ug : user.getUserGroups()) {
            var group = ug.getGroup();
            if (group == null) continue;

            var groupAchievements = groupAchievementRepository.findByGroup_GroupId(group.getGroupId());

            for (var ga : groupAchievements) {
                // 1. Identify what the minimum coin threshold rule is
                int minCoinsRequired = (ga.getMinCoinsRequired() != null) ? ga.getMinCoinsRequired() : 1;

                // 2. Query the actual sum of coins this user contributed to this group
                long coinsContributed = groupStatsRepository.sumCoinsByUserAndGroup(userId, group.getGroupId());

                // 3. Financial Gate
                if (coinsContributed < minCoinsRequired) {
                    continue;
                }

                // 4. Duplicate Gate
                if (!processedGroupAchievements.add(ga.getGroupAchievementsId())) {
                    continue;
                }

                var achievement = ga.getAchievement();
                String key = "GROUP-" + achievement.getAchievementId() + "-" + group.getGroupId();

                AchievementDTO dto = compiled.computeIfAbsent(key, k ->
                        AchievementDTO.builder()
                                .achievementId(achievement.getAchievementId())
                                .achievementName(achievement.getAchievement())
                                .description(achievement.getDescription())
                                .badge(achievement.getBadge())
                                .timesEarned(0L)
                                .entityName(null)
                                .groupName(group.getName())
                                .earnedAt(ga.getEarnedAt())
                                .lastEarnedAt(ga.getEarnedAt())
                                .build()
                );

                dto.setTimesEarned(dto.getTimesEarned() + 1);
                updateDates(dto, ga.getEarnedAt());
            }
        }

        return UserProfileResponse.builder()
                .userId(userId)
                .username(user.getUsername())
                .achievements(new ArrayList<>(compiled.values()))
                .build();
    }

    private void updateDates(AchievementDTO dto, java.time.LocalDateTime date) {
        if (dto.getEarnedAt() == null || date.isBefore(dto.getEarnedAt())) {
            dto.setEarnedAt(date);
        }
        if (dto.getLastEarnedAt() == null || date.isAfter(dto.getLastEarnedAt())) {
            dto.setLastEarnedAt(date);
        }
    }


    public UserProfileResponse getUserGoals(Long userId) {

        var user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        var goals = user.getUserGoals().stream()
                .filter(g -> g.getLeftAt() == null)
                .map(g -> {
                    var instance = g.getGoalInstance();

                    Long actualGoalId = (instance != null && instance.getGoal() != null)
                            ? instance.getGoal().getGoalId()
                            : null;

                    String goalName = (instance != null && instance.getGoal() != null)
                            ? instance.getGoal().getGoal()
                            : null;

                    String entityName = (instance != null && instance.getEntity() != null)
                            ? instance.getEntity().getName()
                            : null;

                    String groupName = (instance != null && instance.getGroup() != null)
                            ? instance.getGroup().getName()
                            : null;

                    return GoalDTO.builder()
                            .goalId(actualGoalId)
                            .userGoalId(g.getUserGoalId())
                            .goalName(goalName)
                            .entityName(entityName)
                            .groupName(groupName)
                            .isActive(g.getIsActive())
                            .build();
                })
                .toList();

        return UserProfileResponse.builder()
                .userId(userId)
                .username(user.getUsername())
                .goals(goals)
                .build();
    }
//    public CustomResponse<UserProfileResponse> getUserCompletedGoals(Long userId, String startDate, String endDate) {
//        try {
//            var user = userRepository.findById(userId)
//                    .orElseThrow(() -> new RuntimeException("User not found"));
//
//            LocalDateTime start = (startDate != null)
//                    ? LocalDate.parse(startDate).atStartOfDay()
//                    : LocalDate.now().withDayOfMonth(1).atStartOfDay();
//
//            LocalDateTime end = (endDate != null)
//                    ? LocalDate.parse(endDate).atTime(23, 59, 59)
//                    : LocalDate.now().withDayOfMonth(LocalDate.now().lengthOfMonth()).atTime(23, 59, 59);
//
//            var completedGoals = userGoalRepository.findByUserUserIdAndIsCompleteTrueAndCompletedAtBetween(userId, start, end)
//                    .stream()
//                    .map(g -> GoalDTO.builder()
//                            .goalId(g.getUserGoalId())
//                            .goalName(g.getGoalInstance().getGoal().getGoal())
//                            .entityName(g.getGoalInstance().getEntity() != null ? g.getGoalInstance().getEntity().getName() : null)
//                            .groupName(g.getGoalInstance().getGroup() != null ? g.getGoalInstance().getGroup().getName() : null)
//                            .isActive(false)
//                            .build())
//                    .toList();
//
//            if (completedGoals.isEmpty()) {
//                return new CustomResponse<>(
//                        "No completed goals found for the specified date range.",
//                        null,
//                        HttpStatus.NO_CONTENT,
//                        "204"
//                );
//            }
//
//            var response = UserProfileResponse.builder()
//                    .userId(userId)
//                    .username(user.getUsername())
//                    .goals(completedGoals)
//                    .build();
//
//            return new CustomResponse<>(
//                    "Completed goals fetched successfully.",
//                    response,
//                    HttpStatus.OK,
//                    "200"
//            );
//
//        } catch (Exception ex) {
//            return new CustomResponse<>(
//                    "Error fetching completed goals: " + ex.getMessage(),
//                    null,
//                    HttpStatus.INTERNAL_SERVER_ERROR,
//                    "500"
//            );
//        }
//    }


    public CustomResponse<UserProfileResponse> getUserCompletedGoals(Long userId, String startDate, String endDate) {
        try {
            var user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // 1. Establish the date structures
            LocalDate startLocalDate = (startDate != null)
                    ? LocalDate.parse(startDate)
                    : LocalDate.now().withDayOfMonth(1);

            LocalDate endLocalDate = (endDate != null)
                    ? LocalDate.parse(endDate)
                    : startLocalDate.withDayOfMonth(startLocalDate.lengthOfMonth());

            LocalDateTime start = startLocalDate.atStartOfDay();
            LocalDateTime end = endLocalDate.atTime(23, 59, 59, 999999999);

            var userGoals = userGoalRepository.findByUserUserIdAndIsCompleteTrueAndCompletedAtBetween(userId, start, end);

            // 2. Format custom message with the active date range if empty
            if (userGoals.isEmpty()) {
                String emptyMessage = String.format(
                        "No completed goals found for the specified date range: %s to %s.",
                        startLocalDate,
                        endLocalDate
                );
                return new CustomResponse<>(
                        emptyMessage,
                        null,
                        HttpStatus.OK,
                        "200"
                );
            }

            // 3. Safe Null Navigation Map
            var completedGoals = userGoals.stream()
                    .map(g -> {
                        var instance = g.getGoalInstance();

                        String goalName = (instance != null && instance.getGoal() != null)
                                ? instance.getGoal().getGoal()
                                : null;

                        String entityName = (instance != null && instance.getEntity() != null)
                                ? instance.getEntity().getName()
                                : null;

                        String groupName = (instance != null && instance.getGroup() != null)
                                ? instance.getGroup().getName()
                                : null;

                        // Null-safe date formatting
                        String formattedCompletedDate = (g.getCompletedAt() != null)
                                ? g.getCompletedAt().format(DATE_FORMATTER)
                                : null;
                        Long actualGoalId = (instance != null && instance.getGoal() != null)
                                ? instance.getGoal().getGoalId()
                                : null;
                        return GoalDTO.builder()
                                .goalId(actualGoalId)
                                .userGoalId(g.getUserGoalId())
                                .goalName(goalName)
                                .entityName(entityName)
                                .groupName(groupName)
                                .isActive(g.getIsActive() != null ? g.getIsActive() : false)
                                // Match your DTO's specific naming convention below:
                                .completedAt(formattedCompletedDate)
                                .build();
                    })
                    .toList();

            var response = UserProfileResponse.builder()
                    .userId(userId)
                    .username(user.getUsername())
                    .goals(completedGoals)
                    .build();

            return new CustomResponse<>(
                    "Completed goals fetched successfully.",
                    response,
                    HttpStatus.OK,
                    "200"
            );

        } catch (Exception ex) {
            return new CustomResponse<>(
                    "Error fetching completed goals: " + ex.getMessage(),
                    null,
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "500"
            );
        }
    }

    public CustomResponse<UserProfileResponse> getUserIncompletedGoals(Long userId, String startDate, String endDate) {
        try {
            var user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // 1. Establish the date structures
            LocalDate startLocalDate = (startDate != null)
                    ? LocalDate.parse(startDate)
                    : LocalDate.now().withDayOfMonth(1);

            LocalDate endLocalDate = (endDate != null)
                    ? LocalDate.parse(endDate)
                    : startLocalDate.withDayOfMonth(startLocalDate.lengthOfMonth());

            LocalDateTime start = startLocalDate.atStartOfDay();
            LocalDateTime end = endLocalDate.atTime(23, 59, 59, 999999999);

            // 2. Filter goals by date range and incompleted status
            var incompletedGoals = user.getUserGoals().stream()
                    .filter(g -> Boolean.FALSE.equals(g.getIsComplete()))
                    .filter(g -> g.getJoinedAt() != null && !g.getJoinedAt().isBefore(start) && !g.getJoinedAt().isAfter(end))
                    .map(g -> {
                        var instanceOpt = Optional.ofNullable(g.getGoalInstance());

                        Long actualGoalId = instanceOpt
                                .map(gi -> gi.getGoal())
                                .map(goal -> goal.getGoalId())
                                .orElse(null);

                        String goalName = instanceOpt
                                .map(gi -> gi.getGoal())
                                .map(goal -> goal.getGoal())
                                .orElse(null);

                        String entityName = instanceOpt
                                .map(gi -> gi.getEntity())
                                .map(entity -> entity.getName())
                                .orElse(null);

                        String groupName = instanceOpt
                                .map(gi -> gi.getGroup())
                                .map(group -> group.getName())
                                .orElse(null);

                        return GoalDTO.builder()
                                .goalId(actualGoalId)
                                .userGoalId(g.getUserGoalId())
                                .goalName(goalName)
                                .entityName(entityName)
                                .groupName(groupName)
                                .isActive(g.getIsActive() != null ? g.getIsActive() : false)
                                .build();
                    })
                    .toList();

            // 3. Format custom message with the active date range if empty
            if (incompletedGoals.isEmpty()) {
                String emptyMessage = String.format(
                        "No incomplete goals found for the specified date range: %s to %s.",
                        startLocalDate,
                        endLocalDate
                );
                return new CustomResponse<>(
                        emptyMessage,
                        null,
                        HttpStatus.OK,
                        "200"
                );
            }

            var response = UserProfileResponse.builder()
                    .userId(userId)
                    .username(user.getUsername())
                    .goals(incompletedGoals)
                    .build();

            return new CustomResponse<>(
                    "Incomplete goals fetched successfully.",
                    response,
                    HttpStatus.OK,
                    "200"
            );

        } catch (Exception ex) {
            return new CustomResponse<>(
                    "Error fetching incomplete goals: " + ex.getMessage(),
                    null,
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "500"
            );
        }
    }

//    public UserProfileResponse getUserIncompletedGoals(Long userId, String startDate, String endDate) {
//
//        var user = userRepository.findById(userId)
//                .orElseThrow(() -> new RuntimeException("User not found"));
//
////        var incompletedGoals = user.getUserGoals().stream()
////                .filter(g -> Boolean.FALSE.equals(g.getIsComplete()))
////                .map(g -> GoalDTO.builder()
////                        .goalId(g.getUserGoalId())
////                        .goalName(g.getGoalInstance().getGoal().getGoal())
////                        .entityName(g.getGoalInstance().getEntity().getName())
////                        .groupName(g.getGoalInstance().getGroup().getName())
////                        .isActive(g.getIsActive())
////                        .build())
////                .toList();
//        var incompletedGoals = user.getUserGoals().stream()
//                .filter(g -> Boolean.FALSE.equals(g.getIsComplete()))
//                .map(g -> {
//                    // Safely resolve GoalInstance since multiple fields depend on it
//                    var instanceOpt = Optional.ofNullable(g.getGoalInstance());
//
//                    String goalName = instanceOpt
//                            .map(gi -> gi.getGoal())
//                            .map(goal -> goal.getGoal())
//                            .orElse(null); // Or use .orElse("No Goal Name")
//
//                    String entityName = instanceOpt
//                            .map(gi -> gi.getEntity())
//                            .map(entity -> entity.getName())
//                            .orElse(null);
//
//                    String groupName = instanceOpt
//                            .map(gi -> gi.getGroup())
//                            .map(group -> group.getName())
//                            .orElse(null);
//
//                    return GoalDTO.builder()
//                            .goalId(g.getUserGoalId())
//                            .goalName(goalName)
//                            .entityName(entityName)
//                            .groupName(groupName)
//                            .isActive(g.getIsActive())
//                            .build();
//                })
//                .toList();
//
//
//        return UserProfileResponse.builder()
//                .userId(userId)
//                .username(user.getUsername())
//                .goals(incompletedGoals)
//                .build();
//    }
    public UserProfileResponse getUserGroups(Long userId) {

        var user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        var groups = user.getUserGroups().stream()
                .map(ug -> GroupDTO.builder()
                        .groupId(ug.getGroup().getGroupId())
                        .name(ug.getGroup().getName())
                        .build())
                .toList();

        return UserProfileResponse.builder()
                .userId(userId)
                .username(user.getUsername())
                .groups(groups)
                .build();
    }
    public CustomResponse<UserProfileResponse> getUserEntities(Long userId) {
        try {
            var user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            var entities = user.getUserEntities().stream()
                    .map(ue -> EntityDTO.builder()
                            .entityId(ue.getEntity().getEntityId())
                            .name(ue.getEntity().getName())
                            .abbreviation(ue.getEntity().getAbbreviation())
                            .build())
                    .toList();

            var response = UserProfileResponse.builder()
                    .userId(userId)
                    .username(user.getUsername())
                    .entities(entities)
                    .build();

            if (entities.isEmpty()) {
                return new CustomResponse<>(
                        "User found but has no associated entities.",
                        response,
                        HttpStatus.NO_CONTENT,
                        String.valueOf(HttpStatus.NO_CONTENT.value())
                );
            }

            return new CustomResponse<>(
                    "User entities fetched successfully.",
                    response,
                    HttpStatus.OK,
                    String.valueOf(HttpStatus.OK.value())
            );

        } catch (NoSuchElementException ex) {
            return new CustomResponse<>(
                    "User not found: " + ex.getMessage(),
                    null,
                    HttpStatus.NOT_FOUND,
                    String.valueOf(HttpStatus.NOT_FOUND.value())
            );

        } catch (IllegalArgumentException ex) {
            return new CustomResponse<>(
                    "Invalid user ID provided: " + ex.getMessage(),
                    null,
                    HttpStatus.BAD_REQUEST,
                    String.valueOf(HttpStatus.BAD_REQUEST.value())
            );

        } catch (Exception ex) {
            return new CustomResponse<>(
                    "Unexpected error while fetching user entities: " + ex.getMessage(),
                    null,
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value())
            );
        }
    }

    public UserProfileResponse getUserFriends(Long userId) {

        var user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Outgoing: user → friend
        var outgoing = friendRepository.findByUserUserId(userId);

        // Incoming: friend → user
        var incoming = friendRepository.findByFriendUserId(userId);

        // Combine both
        var all = Stream.concat(outgoing.stream(), incoming.stream())
                .filter(f -> {
                    int s = f.getFriendStatus().getFriendStatusId();
                    return s == 1 || s == 2 || s == 6; // requested, friends, received
                })
                .map(f -> {

                    // Determine the OTHER user
                    var other = f.getUser().getUserId().equals(userId)
                            ? f.getFriend()
                            : f.getUser();

                    return FriendDTO.builder()
                            .friendId(other.getUserId())
                            .friendUsername(other.getUsername())
                            .statusId(f.getFriendStatus().getFriendStatusId())
                            .status(f.getFriendStatus().getStatus())
                            .statusDescription(f.getFriendStatus().getDescription())
                            .build();
                })
                .toList();

        return UserProfileResponse.builder()
                .userId(userId)
                .username(user.getUsername())
                .friends(all)
                .build();
    }
    // TODO remove
//    public CustomResponse<ContributionSummaryDTO> getUserContributionSummary(Long userId) {
//
//        var user = userRepository.findById(userId).orElse(null);
//
//        if (user == null) {
//            return new CustomResponse<>(
//                    "User not found",
//                    HttpStatus.BAD_REQUEST,
//                    "400"
//            );
//        }
//
//        // Get all contributions for this user
//        var contributions = contributionRepository.findByUserId(userId);
//
//        // Total NIL coins across all entities
//        long totalNilCoins = contributions.stream()
//                .mapToLong(c -> c.getCoinsContributed() != null ? c.getCoinsContributed() : 0)
//                .sum();
//
//        // GROUP AGGREGATION
//        var groupTotals = user.getUserGroups().stream()
//                .map(ug -> {
//                    long steps = contributions.stream()
//                            .filter(c -> c.getEntityId().equals(ug.getGroup().getGroupId()))
//                            .mapToLong(c -> c.getStepsContributed() != null ? c.getStepsContributed() : 0)
//                            .sum();
//
//                    long nil = contributions.stream()
//                            .filter(c -> c.getEntityId().equals(ug.getGroup().getGroupId()))
//                            .mapToLong(c -> c.getCoinsContributed() != null ? c.getCoinsContributed() : 0)
//                            .sum();
//
//                    return GroupContributionDTO.builder()
//                            .groupId(ug.getGroup().getGroupId())
//                            .groupName(ug.getGroup().getName())
//                            .totalSteps(steps)
//                            .totalNilCoins(nil)
//                            .build();
//                })
//                .toList();
//
//        // ENTITY AGGREGATION
//        var entityTotals = user.getUserEntities().stream()
//                .map(ue -> {
//                    long steps = contributions.stream()
//                            .filter(c -> c.getEntityId().equals(ue.getEntity().getEntityId()))
//                            .mapToLong(c -> c.getStepsContributed() != null ? c.getStepsContributed() : 0)
//                            .sum();
//
//                    long nil = contributions.stream()
//                            .filter(c -> c.getEntityId().equals(ue.getEntity().getEntityId()))
//                            .mapToLong(c -> c.getCoinsContributed() != null ? c.getCoinsContributed() : 0)
//                            .sum();
//
//                    return EntityContributionDTO.builder()
//                            .entityId(ue.getEntity().getEntityId())
//                            .entityName(ue.getEntity().getName())
//                            .totalSteps(steps)
//                            .totalNilCoins(nil)
//                            .build();
//                })
//                .toList();
//
//        ContributionSummaryDTO summary = ContributionSummaryDTO.builder()
//                .userId(userId)
//                .totalNilCoins(totalNilCoins)
//                .groupContributions(groupTotals)
//                .entityContributions(entityTotals)
//                .build();
//
//        return new CustomResponse<>(
//                summary,
//                HttpStatus.OK,
//                "200"
//        );
//    }
    /**
     * Retrieves an itemized summary breakdown of a user's contributions across their groups and entities.
     * Computes the exact proportional share of claimed steps and coins using allocation percentages,
     * alongside the absolute lifetime device steps walked.
     *
     * @param userId the unique tracking identifier of the target user
     * @return a wrapped custom response container housing the aggregated contributions breakdown
     */
    public CustomResponse<ContributionSummaryDTO> getUserContributionSummary(Long userId) {

        var user = userRepository.findById(userId).orElse(null);

        if (user == null) {
            return new CustomResponse<>(
                    "User not found",
                    HttpStatus.BAD_REQUEST,
                    "400"
            );
        }

        // Get all contributions for this user
        var contributions = contributionRepository.findByUserId(userId);

        // Total NIL coins across all contributions
        long totalNilCoins = contributions.stream()
                .mapToLong(c -> c.getCoinsContributed() != null ? c.getCoinsContributed() : 0)
                .sum();

        // 🔹 Extract overall monetized claimed steps across all records
        long totalClaimedSteps = contributions.stream()
                .mapToLong(c -> c.getStepsContributed() != null ? c.getStepsContributed() : 0)
                .sum();

        // 🔹 Fetch lifetime raw sensor steps from daily stats history records
        long totalDeviceSteps = dailyStatRepository.sumLifetimeDeviceStepsByUserId(userId);

        // GROUP AGGREGATION (Deduplicated by Unique Group ID)
        java.util.Map<Long, String> uniqueGroups = user.getUserGroups().stream()
                .filter(ug -> ug.getGroup() != null && ug.getGroup().getGroupId() != null)
                .collect(java.util.stream.Collectors.toMap(
                        ug -> ug.getGroup().getGroupId(),
                        ug -> ug.getGroup().getName(),
                        (existing, replacement) -> existing
                ));

        var groupTotals = uniqueGroups.entrySet().stream()
                .map(entry -> {
                    Long targetGroupId = entry.getKey();
                    String groupName = entry.getValue();

                    long claimedSteps = contributions.stream()
                            .mapToLong(c -> {
                                double share = getGroupPercentageShare(c, targetGroupId);
                                long totalSteps = c.getStepsContributed() != null ? c.getStepsContributed() : 0;
                                return Math.round(totalSteps * share);
                            })
                            .sum();

                    long nil = contributions.stream()
                            .mapToLong(c -> {
                                double share = getGroupPercentageShare(c, targetGroupId);
                                long totalCoins = c.getCoinsContributed() != null ? c.getCoinsContributed() : 0;
                                return Math.round(totalCoins * share);
                            })
                            .sum();

                    return GroupContributionDTO.builder()
                            .groupId(targetGroupId)
                            .groupName(groupName)
                            .totalClaimedSteps(claimedSteps)
                            .totalNilCoins(nil)
                            .build();
                })
                .toList();

        // ENTITY AGGREGATION (Deduplicated by Unique Entity ID)
        java.util.Map<Long, String> uniqueEntities = user.getUserEntities().stream()
                .filter(ue -> ue.getEntity() != null && ue.getEntity().getEntityId() != null)
                .collect(java.util.stream.Collectors.toMap(
                        ue -> ue.getEntity().getEntityId(),
                        ue -> ue.getEntity().getName(),
                        (existing, replacement) -> existing
                ));

        var entityTotals = uniqueEntities.entrySet().stream()
                .map(entry -> {
                    Long targetEntityId = entry.getKey();
                    String entityName = entry.getValue();

                    long claimedSteps = contributions.stream()
                            .mapToLong(c -> {
                                double share = getEntityPercentageShare(c, targetEntityId);
                                long totalSteps = c.getStepsContributed() != null ? c.getStepsContributed() : 0;
                                return Math.round(totalSteps * share);
                            })
                            .sum();

                    long nil = contributions.stream()
                            .mapToLong(c -> {
                                double share = getEntityPercentageShare(c, targetEntityId);
                                long totalCoins = c.getCoinsContributed() != null ? c.getCoinsContributed() : 0;
                                return Math.round(totalCoins * share);
                            })
                            .sum();

                    return EntityContributionDTO.builder()
                            .entityId(targetEntityId)
                            .entityName(entityName)
                            .totalClaimedSteps(claimedSteps)
                            .totalNilCoins(nil)
                            .build();
                })
                .toList();

        ContributionSummaryDTO summary = ContributionSummaryDTO.builder()
                .userId(userId)
                .totalNilCoins(totalNilCoins)
                .totalDeviceSteps(totalDeviceSteps)   // Mapped physical movement
                .totalClaimedSteps(totalClaimedSteps) // Mapped ad reward volume
                .groupContributions(groupTotals)
                .entityContributions(entityTotals)
                .build();

        return new CustomResponse<>(
                summary,
                HttpStatus.OK,
                "200"
        );
    }




    @SuppressWarnings("unchecked")
    private double getEntityPercentageShare(Contribution c, Long targetEntityId) {
        if (c == null) return 0.0;

        // Fallback 1: Legacy columns. If direct matching column exists, get 100% allocation
        if (c.getEntityId() != null) {
            return c.getEntityId().equals(targetEntityId) ? 1.0 : 0.0;
        }

        // Fallback 2: Look into new JSON snapshot percentages
        Map<String, Object> snapshot = c.getAllocationSnapshot();
        if (snapshot == null || !snapshot.containsKey("entityAllocations")) return 0.0;

        try {
            var allocations = (List<Map<String, Object>>) snapshot.get("entityAllocations");
            for (Map<String, Object> alloc : allocations) {
                Number entityIdNum = (Number) alloc.get("entityId");
                if (entityIdNum != null && entityIdNum.longValue() == targetEntityId.longValue()) {
                    Number percentage = (Number) alloc.get("percentage");
                    return percentage != null ? percentage.doubleValue() / 100.0 : 0.0;
                }
            }
        } catch (Exception e) {
            // Safe ignore catch block for malformed JSON formats
        }
        return 0.0;
    }

    @SuppressWarnings("unchecked")
    private double getGroupPercentageShare(Contribution c, Long targetGroupId) {
        if (c == null) return 0.0;

        // Fallback 1: Legacy columns.
        if (c.getEntityId() != null) {
            return c.getEntityId().equals(targetGroupId) ? 1.0 : 0.0;
        }

        // Fallback 2: Look into new JSON snapshot percentages
        Map<String, Object> snapshot = c.getAllocationSnapshot();
        if (snapshot == null || !snapshot.containsKey("groupAllocations")) return 0.0;

        try {
            var allocations = (List<Map<String, Object>>) snapshot.get("groupAllocations");
            for (Map<String, Object> alloc : allocations) {
                Number groupIdNum = (Number) alloc.get("groupId");
                if (groupIdNum != null && groupIdNum.longValue() == targetGroupId.longValue()) {
                    Number percentage = (Number) alloc.get("percentage");
                    return percentage != null ? percentage.doubleValue() / 100.0 : 0.0;
                }
            }
        } catch (Exception e) {
            // Safe ignore catch block for malformed JSON formats
        }
        return 0.0;
    }



    /**
     * Fetches consolidated user statistics across a scoped monthly or custom date range template.
     * Maps split tracking properties separating total physical device movement metrics from monetized ad claims.
     *
     * @param userId    the unique tracking identifier of the target user
     * @param startDate optional range open boundary string (defaults to the 1st of the current month)
     * @param endDate   optional range close boundary string (defaults to the end of the current month)
     * @return a wrapped custom response container housing the structured user metrics dashboard profile
     */
    public CustomResponse<UserStatsResponse> getUserStats(Long userId, String startDate, String endDate) {
        try {
            var user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            LocalDateTime start = (startDate != null)
                    ? LocalDate.parse(startDate).atStartOfDay()
                    : LocalDate.now().withDayOfMonth(1).atStartOfDay();

            LocalDateTime end = (endDate != null)
                    ? LocalDate.parse(endDate).atTime(23, 59, 59)
                    : LocalDate.now().withDayOfMonth(LocalDate.now().lengthOfMonth()).atTime(23, 59, 59);

            // 1. Fetch total monetized claimed steps and coins for the month from your contributions ledger
            var contributionTotalDTO = contributionRepository.getUserMonthlyTotals(userId, start, end);

            // 2. Fetch raw sensor device steps from your daily stats history records over the same time window
            long totalDeviceSteps = dailyStatRepository.sumDeviceStepsByUserIdAndDateRange(userId, start.toLocalDate(), end.toLocalDate());

            // Active goals for the month
            var activeGoals = userGoalRepository.findByUserUserIdAndIsActiveTrue(userId)
                    .stream()
                    .map(g -> mapToGoalDTO(g, true))
                    .toList();

            // Completed goals for the month
            var completedGoals = userGoalRepository.findByUserUserIdAndIsCompleteTrueAndCompletedAtBetween(userId, start, end)
                    .stream()
                    .map(g -> mapToGoalDTO(g, false))
                    .toList();

            // Achievements (with times earned)
            var achievements = userAchievementRepository.getUserAchievementsWithCount(userId, start, end)
                    .stream()
                    .map(a -> AchievementDTO.builder()
                            .achievementId(a.getAchievementId())
                            .achievementName(a.getAchievementName())
                            .timesEarned(a.getTimesEarned())
                            .entityName(a.getEntityName())
                            .groupName(a.getGroupName())
                            .earnedAt(a.getEarnedAt())
                            .lastEarnedAt(a.getLastEarnedAt())
                            .build())
                    .toList();

            var response = UserStatsResponse.builder()
                    .userId(userId)
                    .username(user.getUsername())
                    .totalDeviceSteps(totalDeviceSteps)
                    .totalClaimedSteps(contributionTotalDTO.getTotalClaimedSteps())
                    .totalCoins(contributionTotalDTO.getTotalNilCoins())
                    .activeGoals(activeGoals)
                    .completedGoals(completedGoals)
                    .achievements(achievements)
                    .build();

            return new CustomResponse<>(
                    "User stats fetched successfully.",
                    response,
                    HttpStatus.OK,
                    "200"
            );

        } catch (Exception ex) {
            return new CustomResponse<>(
                    "Error fetching user stats: " + ex.getMessage(),
                    null,
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "500"
            );
        }
    }

    private GoalDTO mapToGoalDTO(UserGoal g, boolean isActive) {
        var instance = g.getGoalInstance();

        Long actualGoalId = (instance != null && instance.getGoal() != null)
                ? instance.getGoal().getGoalId()
                : null;

        String goalName = (instance != null && instance.getGoal() != null)
                ? instance.getGoal().getGoal()
                : null;

        String entityName = (instance != null && instance.getEntity() != null)
                ? instance.getEntity().getName()
                : null;

        String groupName = (instance != null && instance.getGroup() != null)
                ? instance.getGroup().getName()
                : null;

        return GoalDTO.builder()
                .goalId(actualGoalId)
                .userGoalId(g.getUserGoalId())
                .goalName(goalName)
                .entityName(entityName)
                .groupName(groupName)
                .isActive(isActive)
                .build();
    }

    /**
     * Retrieves aggregated user physical and transactional metrics broken down by a specific period key.
     * Separates raw phone sensor tracker metrics from active ad claim conversions across timelines,
     * calculating a real-time conversion efficiency claim ratio.
     *
     * @param userId     the unique tracking identifier of the target user
     * @param startDate  the calendar start date parameter boundary
     * @param endDate    the calendar end date parameter boundary
     * @param periodType the timeline slicing type configuration indicator ("DAILY", "WEEKLY", "MONTHLY", "YEARLY")
     * @return a wrapped custom response container housing the historical chart summaries
     */
    public CustomResponse<UserStatsSummaryDTO> getUserStatsByPeriod(
            Long userId,
            LocalDate startDate,
            LocalDate endDate,
            String periodType
    ) {
        try {
            var user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // 1. Load raw contribution claims for the requested date range
            List<Contribution> contributions =
                    contributionRepository.findByUserIdAndDateRange(
                            userId,
                            startDate.atStartOfDay(),
                            endDate.plusDays(1).atStartOfDay()
                    );

            // 2. Load pre-aggregated analytical device records over the same time window
            List<DailyStat> dailyStats =
                    dailyStatRepository.findByUserIdAndDateBetween(userId, startDate, endDate);

            // Group contributions by period key (Claimed Steps and Coins)
            Map<String, List<Contribution>> groupedContributions = contributions.stream()
                    .collect(Collectors.groupingBy(c -> helper.getPeriodKey(c.getCreatedAt(), periodType)));

            // Group raw daily device statistics by period key
            Map<String, List<DailyStat>> groupedDailyStats = dailyStats.stream()
                    .collect(Collectors.groupingBy(d -> helper.getPeriodKey(d.getDate().atStartOfDay(), periodType)));

            // Combine distinct period keys from both streams to ensure no data gaps
            Set<String> allPeriodKeys = new java.util.HashSet<>();
            allPeriodKeys.addAll(groupedContributions.keySet());
            allPeriodKeys.addAll(groupedDailyStats.keySet());

            // Build per-period stats matrix
            List<UserPeriodStatsDTO> periodStats = allPeriodKeys.stream()
                    .map(key -> {
                        List<Contribution> contribList = groupedContributions.getOrDefault(key, java.util.Collections.emptyList());
                        List<DailyStat> statList = groupedDailyStats.getOrDefault(key, java.util.Collections.emptyList());

                        long totalClaimedSteps = contribList.stream().mapToLong(Contribution::getStepsContributed).sum();
                        long totalCoins = contribList.stream().mapToLong(Contribution::getCoinsContributed).sum();
                        long totalDeviceSteps = statList.stream().mapToLong(DailyStat::getTotalDeviceSteps).sum();

                        // 🔹 Calculate itemized interval conversion ratio safely
                        double claimRatio = totalDeviceSteps == 0
                                ? 0.0
                                : ((double) totalClaimedSteps / totalDeviceSteps) * 100.0;

                        return UserPeriodStatsDTO.builder()
                                .period(key)
                                .totalDeviceSteps(totalDeviceSteps)
                                .totalClaimedSteps(totalClaimedSteps)
                                .totalCoins(totalCoins)
                                .claimRatio(Math.round(claimRatio * 100.0) / 100.0) // Round to 2 decimal places
                                .build();
                    })
                    .sorted(Comparator.comparing(UserPeriodStatsDTO::getPeriod))
                    .toList();

            // Global totals across intervals
            long totalDeviceStepsAll = periodStats.stream().mapToLong(UserPeriodStatsDTO::getTotalDeviceSteps).sum();
            long totalClaimedStepsAll = periodStats.stream().mapToLong(UserPeriodStatsDTO::getTotalClaimedSteps).sum();
            long totalCoinsAll = periodStats.stream().mapToLong(UserPeriodStatsDTO::getTotalCoins).sum();
            int numberOfPeriods = periodStats.size();

            // Calculate exact averages mapping to the split updates
            double avgDeviceStepsPerPeriod = numberOfPeriods == 0 ? 0 : (double) totalDeviceStepsAll / numberOfPeriods;
            double avgClaimedStepsPerPeriod = numberOfPeriods == 0 ? 0 : (double) totalClaimedStepsAll / numberOfPeriods;
            double avgCoinsPerPeriod = numberOfPeriods == 0 ? 0 : (double) totalCoinsAll / numberOfPeriods;

            // 🔹 Calculate global average claim conversion ratio across all periods safely
            double avgClaimRatio = totalDeviceStepsAll == 0
                    ? 0.0
                    : ((double) totalClaimedStepsAll / totalDeviceStepsAll) * 100.0;

            // Build response layout wrapper card
            UserStatsSummaryDTO summary = UserStatsSummaryDTO.builder()
                    .avgDeviceSteps(avgDeviceStepsPerPeriod)
                    .avgClaimedSteps(avgClaimedStepsPerPeriod)
                    .avgCoins(avgCoinsPerPeriod)
                    .avgClaimRatio(Math.round(avgClaimRatio * 100.0) / 100.0) // Round to 2 decimal places
                    .periodStats(periodStats)
                    .build();

            return new CustomResponse<>(
                    "User stats fetched successfully.",
                    summary,
                    HttpStatus.OK,
                    "200"
            );

        } catch (Exception ex) {
            return new CustomResponse<>(
                    "Unexpected error while fetching stats: " + ex.getMessage(),
                    null,
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "500"
            );
        }
    }


    public UserGoalDashboardResponse getUserGoalDashboard(Long userId) {

        var user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        try {
            /*
             * ============================================================
             * USER GOALS
             * ============================================================
             */
            Map<String, List<UserGoal>> groupedUserGoals =
                    user.getUserGoals().stream()
                            .filter(ug -> ug.getLeftAt() == null
                                    && ug.getGoalInstance() != null
                                    && ug.getGoalInstance().getGoal() != null
                                    && ug.getGoalInstance().getEntity() == null
                                    && ug.getGoalInstance().getGroup() == null)
                            .collect(Collectors.groupingBy(ug ->
                                    ug.getGoalInstance().getGoal().getGoalId() + "_" + ug.getGoalInstance().getGoalInstanceId()
                            ));

            List<GoalProgressDTO> userGoals =
                    groupedUserGoals.values().stream()
                            .map(ugList -> {
                                UserGoal firstUg = ugList.get(0);
                                GoalInstance gi = firstUg.getGoalInstance();
                                GoalProgressDTO firstDto = helper.toGoalProgressDTO(gi);

                                List<GoalProgressDTO> goalList = ugList.stream()
                                        .map(ug -> helper.toGoalProgressDTO(ug.getGoalInstance()))
                                        .toList();

                                long totalSteps = goalList.stream()
                                        .mapToLong(g -> g.getStepsContributed() != null ? g.getStepsContributed() : 0L)
                                        .sum();

                                long totalCoins = goalList.stream()
                                        .mapToLong(g -> g.getCoinsContributed() != null ? g.getCoinsContributed() : 0L)
                                        .sum();

                                BigDecimal totalDollarAmount = goalList.stream()
                                        .map(g -> g.getDollarAmount() != null ? g.getDollarAmount() : BigDecimal.ZERO)
                                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                                Long requiredSteps = firstDto.getRequiredSteps();
                                Long requiredCoins = firstDto.getRequiredCoins();
                                long rawAmount = (requiredSteps != null && requiredSteps > 0)
                                        ? totalSteps
                                        : ((requiredCoins != null && requiredCoins > 0) ? totalCoins : totalSteps);

                                Long currentAmount = Math.max(0L, rawAmount);

                                double progressPct = 0.0;
                                if (requiredSteps != null && requiredSteps > 0) {
                                    progressPct = (totalSteps * 100.0) / requiredSteps;
                                } else if (requiredCoins != null && requiredCoins > 0) {
                                    progressPct = (totalCoins * 100.0) / requiredCoins;
                                }

                                boolean isExpiredByDate = gi.getEndDate() != null && gi.getEndDate().isBefore(LocalDate.now());
                                boolean isComplete = Boolean.TRUE.equals(firstUg.getIsComplete())
                                        || firstDto.isComplete()
                                        || progressPct >= 100.0;

                                // Must be active on BOTH UserGoal and parent GoalInstance, and not completed/expired
                                boolean ugActiveFlag = firstUg.getIsActive() != null ? firstUg.getIsActive() : true;
                                boolean isActive = ugActiveFlag && firstDto.isActive() && !isComplete && !isExpiredByDate;

                                String status;
                                if (isComplete) {
                                    status = "COMPLETED";
                                } else if (isExpiredByDate) {
                                    status = "EXPIRED";
                                } else if (isActive) {
                                    status = "ACTIVE";
                                } else {
                                    status = "INACTIVE";
                                }

                                return GoalProgressDTO.builder()
                                        .goalId(firstDto.getGoalId())
                                        .goalName(firstDto.getGoalName())
                                        .requiredSteps(requiredSteps)
                                        .requiredCoins(requiredCoins)
                                        .currentAmount(currentAmount)
                                        .progressPct(progressPct)
                                        .stepsContributed(totalSteps)
                                        .coinsContributed(totalCoins)
                                        .stepsNeeded(requiredSteps)
                                        .coinsNeeded(requiredCoins)
                                        .dollarAmount(totalDollarAmount)
                                        .active(isActive)
                                        .isComplete(isComplete)
                                        .status(status)
                                        .entityId(null)
                                        .groupId(null)
                                        .goalInstanceId(firstDto.getGoalInstanceId())
                                        .joined(true)
                                        .build();
                            })
                            .toList();

            /*
             * ============================================================
             * ENTITY GOALS
             * ============================================================
             */
            Map<Long, EntityGoalProgressDTO> entityMap = new LinkedHashMap<>();

            for (var ue : user.getUserEntities().stream()
                    .filter(ue -> ue.getLeftAt() == null)
                    .toList()) {

                var entity = ue.getEntity();
                if (entityMap.containsKey(entity.getEntityId())) {
                    continue;
                }

                CustomResponse<EntityDetailsDTO> entityDetailsResponse =
                        entityService.getEntitiesDetails(entity.getEntityId(), userId, true);

                EntityDetailsDTO entityDetails = (EntityDetailsDTO) entityDetailsResponse.getObject();

                entityMap.put(
                        entity.getEntityId(),
                        EntityGoalProgressDTO.builder()
                                .entityId(entity.getEntityId())
                                .entityName(entity.getName())
                                .goals(entityDetails.getActiveGoals())
                                .memberCount(entityDetails.getMemberCount())
                                .build()
                );
            }

            /*
             * ============================================================
             * GROUP GOALS
             * ============================================================
             */
            Map<Long, GroupGoalProgressDTO> groupMap = new LinkedHashMap<>();

            for (var ug : user.getUserGroups().stream()
                    .filter(ug -> ug.getLeftAt() == null)
                    .toList()) {

                var group = ug.getGroup();
                if (groupMap.containsKey(group.getGroupId())) {
                    continue;
                }

                CustomResponse<GroupDetailsDTO> groupDetailsResponse =
                        groupService.getGroupDetails(group.getGroupId(), userId, true);

                GroupDetailsDTO groupDetails = (GroupDetailsDTO) groupDetailsResponse.getObject();

                groupMap.put(
                        group.getGroupId(),
                        GroupGoalProgressDTO.builder()
                                .groupId(group.getGroupId())
                                .groupName(group.getName())
                                .goals(groupDetails.getActiveGoals())
                                .memberCount(groupDetails.getMemberCount())
                                .build()
                );
            }

            /*
             * ============================================================
             * FINAL RESPONSE
             * ============================================================
             */
            return UserGoalDashboardResponse.builder()
                    .userId(userId)
                    .username(user.getUsername())
                    .userGoals(userGoals)
                    .entityGoals(new ArrayList<>(entityMap.values()))
                    .groupGoals(new ArrayList<>(groupMap.values()))
                    .build();

        } catch (Exception ex) {
            throw new RuntimeException("Error building dashboard: " + ex.getMessage());
        }
    }


    @Transactional(readOnly = true)
    public List<UserSearchDTO> searchUsersByUsername(String query) {
        String trimmed = (query == null) ? "" : query.trim();
        if (trimmed.length() < MIN_SEARCH_LENGTH) {
            return List.of();
        }

        return userRepository.searchByUsernamePrefix(
                trimmed,
                PageRequest.of(0, MAX_SEARCH_RESULTS)
        );
    }


}

