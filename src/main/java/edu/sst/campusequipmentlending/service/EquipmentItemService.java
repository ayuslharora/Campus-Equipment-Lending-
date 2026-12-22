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
public class EquipmentItemService {
    private final EquipmentItemRepository repo;
    private final Validator validator;
    private final LendingDeskProfileRepository profiles;
    public EquipmentItemService(EquipmentItemRepository repo, Validator validator, LendingDeskProfileRepository profiles) {
        this.repo = repo;
        this.validator = validator;
        this.profiles = profiles;
    }
    private static ResponseStatusException missing(String resource) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, resource + " not found");
    }
    private EquipmentItem entity(Long id) { return repo.findById(id).orElseThrow(() -> missing("Record")); }
    private EquipmentItemResponse response(EquipmentItem e) {
        return new EquipmentItemResponse(e.getId(), e.getTitle(), e.getDescription(), Set.copyOf(e.getTags()), e.getOwner().getId());
    }
    private EquipmentItemResponse apply(EquipmentItem e, EquipmentItemReplaceRequest r) {
        if (!validator.validate(r).isEmpty())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid fields");
        e.setTitle(r.title());
        e.setDescription(r.description());
        e.setTags(r.tags());
        e.setOwner(profiles.findById(r.ownerId()).orElseThrow(() -> missing("Owner")));

        return response(repo.saveAndFlush(e));
    }
    public EquipmentItemResponse create(EquipmentItemCreateRequest r) {
        return apply(new EquipmentItem(), new EquipmentItemReplaceRequest(r.title(), r.description(), r.tags(), r.ownerId()));
    }
    @Transactional(readOnly = true)
    public List<EquipmentItemResponse> findAll() { return repo.findAll().stream().map(this::response).toList(); }
    @Transactional(readOnly = true)
    public EquipmentItemResponse findById(Long id) { return response(entity(id)); }
    public EquipmentItemResponse replace(Long id, EquipmentItemReplaceRequest r) { return apply(entity(id), r); }
    public EquipmentItemResponse patch(Long id, EquipmentItemPatchRequest p) {
        EquipmentItem e = entity(id);
        return apply(e, new EquipmentItemReplaceRequest(p.getTitle() != null ? p.getTitle() : e.getTitle(), p.getDescription() != null ? p.getDescription() : e.getDescription(), p.getTags() != null ? p.getTags() : e.getTags(), p.getOwnerId() != null ? p.getOwnerId() : e.getOwner().getId()));
    }
    @Transactional(readOnly = true)
    public List<EquipmentItemResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tag is required");
        return repo.findDistinctByTag(tag.trim()).stream().map(this::response).toList();
    }

    public List<EquipmentItemResponse> findByOwnerId(Long ownerId) {
        if (!profiles.existsById(ownerId)) throw missing("Owner");
        return repo.findByOwner_Id(ownerId).stream().map(this::response).toList();
    }

}
