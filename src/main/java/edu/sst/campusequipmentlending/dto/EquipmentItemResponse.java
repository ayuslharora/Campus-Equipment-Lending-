package edu.sst.campusequipmentlending.dto;

import java.util.Set;

public record EquipmentItemResponse(Long id, String title, String description, Set<String> tags, Long ownerId) {}
