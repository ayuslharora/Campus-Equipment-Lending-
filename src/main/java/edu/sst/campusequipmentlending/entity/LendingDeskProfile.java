package edu.sst.campusequipmentlending.entity;


import jakarta.persistence.*;
import java.util.*;

@Entity
@Table(name = "profiles")
public class LendingDeskProfile {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String name;
    @Column(nullable = false, unique = true)
    private String email;
    @Column(nullable = false, length = 2000)
    private String description;
    @ElementCollection
    @CollectionTable(name = "profiles_tags", joinColumns = @JoinColumn(name = "record_id"))
    @Column(name = "tag", nullable = false)
    private Set<String> tags = new HashSet<>();
    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Set<String> getTags() { return tags; }
    public void setTags(Set<String> tags) { this.tags = tags; }

}
