package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.*;
import java.util.Set;

public record LendingDeskProfileReplaceRequest(@NotBlank @Size(max = 255) String name, @NotBlank @Email String email, @NotBlank @Size(max = 2000) String description, @NotEmpty Set<@NotBlank @Size(max = 255) String> tags) {}
