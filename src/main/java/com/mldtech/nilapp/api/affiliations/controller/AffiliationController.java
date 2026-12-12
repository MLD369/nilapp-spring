package com.mldtech.nilapp.api.affiliations.controller;

import com.mldtech.nilapp.api.affiliations.model.Affiliation;
import com.mldtech.nilapp.api.affiliations.service.AffiliationService;
import com.mldtech.nilapp.api.users.dto.AffiliationDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/affiliations")
@RequiredArgsConstructor
public class AffiliationController {

    private final AffiliationService service;

    @GetMapping
    public List<Affiliation> getAllAffiliations() {
        return service.getAllAffiliations();
    }

    @GetMapping("/{id}")
    public Affiliation getAffiliation(@PathVariable Long id) {
        return service.getAffiliation(id);
    }

    @PostMapping
    public Affiliation createAffiliation(@RequestBody Affiliation affiliation) {
        return service.createAffiliation(affiliation);
    }

    @PutMapping("/{id}")
    public Affiliation updateAffiliation(
            @PathVariable Long id,
            @RequestBody Affiliation updated
    ) {
        return service.updateAffiliation(id, updated);
    }

    @DeleteMapping("/{id}")
    public void deleteAffiliation(@PathVariable Long id) {
        service.deleteAffiliation(id);
    }

    /**
     * Fetches all affiliations filtered by their affiliation type ID.
     * Example: GET /api/v1/affiliations/type/1
     *
     * @param affiliationTypeId The ID of the affiliation type
     * @return 200 OK with the list of matching AffiliationDTOs
     */
    @GetMapping("/type/{affiliationTypeId}")
    public ResponseEntity<List<AffiliationDTO>> getAffiliationsByType(
            @PathVariable Long affiliationTypeId) {
        return ResponseEntity.ok(service.getAffiliationsByType(affiliationTypeId));
    }

}
