package edu.sst.campusequipmentlending.controller;


import edu.sst.campusequipmentlending.dto.*;
import edu.sst.campusequipmentlending.service.LendingDeskProfileService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/profiles")
public class LendingDeskProfileController {
    private final LendingDeskProfileService service;
    public LendingDeskProfileController(LendingDeskProfileService service) { this.service = service; }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public LendingDeskProfileResponse create(@Valid @RequestBody LendingDeskProfileCreateRequest r) { return service.create(r); }
    @GetMapping
    public List<LendingDeskProfileResponse> findAll() { return service.findAll(); }
    @GetMapping("/{id}")
    public LendingDeskProfileResponse findById(@PathVariable Long id) { return service.findById(id); }
    @PutMapping("/{id}")
    public LendingDeskProfileResponse replace(@PathVariable Long id, @Valid @RequestBody LendingDeskProfileReplaceRequest r) { return service.replace(id, r); }
    @PatchMapping("/{id}")
    public LendingDeskProfileResponse patch(@PathVariable Long id, @RequestBody LendingDeskProfilePatchRequest r) { return service.patch(id, r); }
    @GetMapping("/search")
    public List<LendingDeskProfileResponse> searchByTag(@RequestParam String tag) { return service.searchByTag(tag); }

}
