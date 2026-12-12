package com.mldtech.nilapp.api.affiliations.service;

import com.mldtech.nilapp.api.affiliations.model.Affiliation;
import com.mldtech.nilapp.api.affiliations.repository.AffiliationRepository;
import com.mldtech.nilapp.api.users.dto.AffiliationDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AffiliationService {

    private final AffiliationRepository affiliationRepository;

    public List<Affiliation> getAllAffiliations() {
        return affiliationRepository.findAll();
    }

    public Affiliation getAffiliation(Long id) {
        return affiliationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Affiliation not found"));
    }

    public Affiliation createAffiliation(Affiliation affiliation) {

        if (affiliationRepository.existsByName(affiliation.getName())) {
            throw new RuntimeException("Affiliation already exists");
        }

        return affiliationRepository.save(affiliation);
    }

    public Affiliation updateAffiliation(Long id, Affiliation updated) {
        Affiliation existing = getAffiliation(id);

        existing.setName(updated.getName());

        return affiliationRepository.save(existing);
    }

    public void deleteAffiliation(Long id) {
        affiliationRepository.deleteById(id);
    }

    /**
     * Retrieves all affiliations associated with a given affiliation type ID.
     *
     * @param affiliationTypeId The ID of the affiliation type (e.g., Federation, Conference, League)
     * @return List of AffiliationDTO objects matching that type
     */
    @Transactional(readOnly = true)
    public List<AffiliationDTO> getAffiliationsByType(Long affiliationTypeId) {
        return affiliationRepository
                .findByAffiliationType_AffiliationTypeIdOrderByNameAsc(affiliationTypeId)
                .stream()
                .map(a -> new AffiliationDTO(
                        a.getAffiliationId(),
                        a.getName(),
                        a.getDescription(),
                        a.getAffiliationType() != null ? a.getAffiliationType().getAffiliationTypeId() : null,
                        a.getAffiliationType() != null ? a.getAffiliationType().getName() : null
                ))
                .toList();
    }

}
