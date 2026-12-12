package com.mldtech.nilapp.api.group.controller;

import com.mldtech.nilapp.api.group.model.Group;
import com.mldtech.nilapp.api.group.service.GroupService;
import com.mldtech.nilapp.api.users.dto.*;
import com.mldtech.nilapp.helper.CustomResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/groups")
@RequiredArgsConstructor
public class GroupController {

    private final GroupService service;

    @GetMapping
    public List<Group> getAllGroups() {
        return service.getAllGroups();
    }

    @GetMapping("/{groupId}")
    public Group getGroup(@PathVariable Long groupId) {
        return service.getGroup(groupId);
    }

    @GetMapping("/{groupId}/details")
    public CustomResponse<GroupDetailsDTO> getGroupDetails(
            @PathVariable Long groupId,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false, defaultValue = "false") boolean includeUserGoals
    ) {
        return service.getGroupDetails(groupId, userId, includeUserGoals);
    }

    /*
 ✔ Group → created FIRST
  ✔ GroupGoals Defaults → add default goal pots
  ✔ GroupEntity → created AFTER Entity AND Group
✔ Goal Instance → created AFTER Entity
    make achievement
    make goal
    make goal instance
      */
    /**
     * Creates a new Group and initializes its permanent default coin pot.
     *
     * @param request Payload containing the group name
     * @return GroupDTO with the newly generated groupId
     */
    @PostMapping
    public GroupDTO createGroup(@RequestBody CreateGroupRequest request) {
        return service.createGroup(request);
    }


    @PutMapping("/{groupId}")
    public Group updateGroup(@PathVariable Long groupId, @RequestBody Group updated) {
        return service.updateGroup(groupId, updated);
    }

    @DeleteMapping("/{groupId}")
    public void deleteGroup(@PathVariable Long groupId) {
        service.deleteGroup(groupId);
    }

    /**
     * Attaches one or multiple existing entities to a group.
     *
     * @param groupId The ID of the target group
     * @param request Payload containing the list of entity IDs
     * @return CustomResponse with the count of new links created
     */
    @PostMapping("/{groupId}/entities/bulk")
    public ResponseEntity<CustomResponse<?>> addEntitiesToGroup(
            @PathVariable Long groupId,
            @RequestBody BulkAddEntitiesToGroupRequest request) {
        CustomResponse<?> response = service.addEntitiesToGroup(groupId, request.entityIds());
        return ResponseEntity.status(Integer.parseInt(response.getStatusCode())).body(response);
    }

    /**
     * Attaches one or multiple existing groups to a specific entity.
     *
     * @param entityId The ID of the target entity
     * @param request  Payload containing the list of group IDs
     * @return CustomResponse with the count of new links created
     */
    @PostMapping("/entities/{entityId}/bulk")
    public ResponseEntity<CustomResponse<?>> addGroupsToEntity(
            @PathVariable Long entityId,
            @RequestBody BulkAddGroupsToEntityRequest request) {
        CustomResponse<?> response = service.addGroupsToEntity(entityId, request.groupIds());
        return ResponseEntity.status(Integer.parseInt(response.getStatusCode())).body(response);
    }

}

