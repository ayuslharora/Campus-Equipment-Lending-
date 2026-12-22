package edu.sst.campusequipmentlending.service;


import edu.sst.campusequipmentlending.dto.*;
import edu.sst.campusequipmentlending.entity.*;
import edu.sst.campusequipmentlending.repository.*;
import jakarta.validation.Validator;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@Service
@Transactional
public class LendingDeskProfileService {
    private final LendingDeskProfileRepository repo;
    private final Validator validator;
    public LendingDeskProfileService(LendingDeskProfileRepository repo, Validator validator) {
        this.repo = repo;
        this.validator = validator;
    }
    private static ResponseStatusException missing(String resource) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, resource + " not found");
    }
    private LendingDeskProfile entity(Long id) { return repo.findById(id).orElseThrow(() -> missing("Record")); }
    private LendingDeskProfileResponse response(LendingDeskProfile e) {
        return new LendingDeskProfileResponse(e.getId(), e.getName(), e.getEmail(), e.getDescription(), Set.copyOf(e.getTags()));
    }
    private LendingDeskProfileResponse apply(LendingDeskProfile e, LendingDeskProfileReplaceRequest r) {
        if (!validator.validate(r).isEmpty())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid fields");
        repo.findByEmailIgnoreCase(r.email().trim()).ifPresent(existing -> {
            if (!Objects.equals(existing.getId(), e.getId()))
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Contact email already exists");
        });
        e.setName(r.name());
        e.setEmail(r.email().trim().toLowerCase(Locale.ROOT));
        e.setDescription(r.description());
        e.setTags(r.tags());

        try { return response(repo.saveAndFlush(e)); }
        catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Contact email already exists", ex);
        }
    }
    public LendingDeskProfileResponse create(LendingDeskProfileCreateRequest r) {
        return apply(new LendingDeskProfile(), new LendingDeskProfileReplaceRequest(r.name(), r.email(), r.description(), r.tags()));
    }
    @Transactional(readOnly = true)
    public List<LendingDeskProfileResponse> findAll() { return repo.findAll().stream().map(this::response).toList(); }
    @Transactional(readOnly = true)
    public LendingDeskProfileResponse findById(Long id) { return response(entity(id)); }
    public LendingDeskProfileResponse replace(Long id, LendingDeskProfileReplaceRequest r) { return apply(entity(id), r); }
    public LendingDeskProfileResponse patch(Long id, LendingDeskProfilePatchRequest p) {
        LendingDeskProfile e = entity(id);
        return apply(e, new LendingDeskProfileReplaceRequest(p.getName() != null ? p.getName() : e.getName(), p.getEmail() != null ? p.getEmail() : e.getEmail(), p.getDescription() != null ? p.getDescription() : e.getDescription(), p.getTags() != null ? p.getTags() : e.getTags()));
    }
    @Transactional(readOnly = true)
    public List<LendingDeskProfileResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tag is required");
        return repo.findDistinctByTag(tag.trim()).stream().map(this::response).toList();
    }

}
