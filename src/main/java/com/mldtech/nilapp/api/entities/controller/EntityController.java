package com.mldtech.nilapp.api.entities.controller;

import com.mldtech.nilapp.api.entities.model.Entities;
import com.mldtech.nilapp.api.entities.service.EntityService;
import com.mldtech.nilapp.api.group.service.GroupService;
import com.mldtech.nilapp.api.users.dto.*;
import com.mldtech.nilapp.helper.CustomResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/entities")
@RequiredArgsConstructor
public class EntityController {

    private final EntityService entityService;
    private final GroupService groupService;

    @GetMapping
    public CustomResponse<List<EntityDTO>> getAllEntities() {
        return entityService.getAllEntities();
    }

    @GetMapping("/{entityId}")
    public Entities getEntity(@PathVariable Long entityId) {
        return entityService.getEntities(entityId);
    }

    @GetMapping("/{entityId}/details")
    public CustomResponse<EntityDetailsDTO> getEntitiesDetails(
            @PathVariable Long entityId,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false, defaultValue = "false") boolean includeUserGoals
    ) {
        return entityService.getEntitiesDetails(entityId, userId, includeUserGoals);
    }


    /*
✔ EntityType → must exist BEFORE creating Entity
✔ Entity → created FIRST
✔ EntityGoal Defaults → add default goal pots
✔ EntityAffiliation → created AFTER Entity
✔ Goal Instance → created AFTER Entity
    make achievement
    make goal
    make goal instance
✔ GroupEntity → created AFTER Entity AND Group
     */
    @PostMapping
    public Entities createEntity(@RequestBody CreateEntityRequest request) {
        return entityService.createEntities(request);
    }
    /*
    Sample request
    {
  "name": "Test creating default goals entity",
  "abbreviation": "TCDG",
  "associatedSchool": "Test University",
  "entityTypesId": 1,
  "isActive": true,
  "primaryColor": "Blue",
  "secondaryColor": "Gray",
  "sportingAffiliations": null,
  "taxId": "taxid"
}

     */

    @PutMapping("/{entityId}")
    public Entities updateEntity(@PathVariable Long entityId, @RequestBody Entities updated) {
        return entityService.updateEntities(entityId, updated);
    }

    @DeleteMapping("/{entityId}")
    public void deleteEntity(@PathVariable Long entityId) {
        entityService.deleteEntities(entityId);
    }

    /**
     * Links one or more affiliations to an existing entity in a single transaction.
     * Skips any affiliation IDs that are already associated with the entity.
     *
     * @param entityId The ID of the target entity
     * @param request  Payload containing the list of affiliation IDs to attach
     * @return CustomResponse summarizing how many new affiliation links were created
     */
    @PostMapping("/{entityId}/affiliations/bulk")
    public ResponseEntity<CustomResponse<?>> addAffiliationsToEntity(
            @PathVariable Long entityId,
            @RequestBody BulkAddAffiliationsRequest request) {
        CustomResponse<?> response = entityService.addAffiliationsToEntity(entityId, request.affiliationIds());
        return ResponseEntity.status(Integer.parseInt(response.getStatusCode())).body(response);
    }
    /**
     * Retrieves all groups affiliated with a specific entity.
     * Example: GET /api/v1/entities/1/groups
     *
     * @param entityId The ID of the target entity
     * @param userId   The authenticated user ID from the JWT principal
     * @return CustomResponse wrapping the list of GroupDTO objects
     */
    @GetMapping("/{entityId}/groups")
    public ResponseEntity<CustomResponse<List<GroupDTO>>> getGroupsByEntity(
            @PathVariable Long entityId,
            @AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(entityService.getGroupsByEntityId(entityId, userId));
    }

}

