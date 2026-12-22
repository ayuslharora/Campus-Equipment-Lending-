package edu.sst.campusequipmentlending.entity;


import jakarta.persistence.*;
import java.util.*;

@Entity
@Table(name = "listings")
public class EquipmentItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String title;
    @Column(nullable = false, length = 2000)
    private String description;
    @ElementCollection
    @CollectionTable(name = "listings_tags", joinColumns = @JoinColumn(name = "record_id"))
    @Column(name = "tag", nullable = false)
    private Set<String> tags = new HashSet<>();
    public Long getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Set<String> getTags() { return tags; }
    public void setTags(Set<String> tags) { this.tags = tags; }

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private LendingDeskProfile owner;
    public LendingDeskProfile getOwner() { return owner; }
    public void setOwner(LendingDeskProfile owner) { this.owner = owner; }

}
