package edu.sst.campusequipmentlending.repository;


import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.*;

public interface LendingDeskProfileRepository extends JpaRepository<LendingDeskProfile, Long> {
    @Query("select distinct e from LendingDeskProfile e join e.tags t where lower(t) = lower(:tag)")
    List<LendingDeskProfile> findDistinctByTag(@Param("tag") String tag);
    Optional<LendingDeskProfile> findByEmailIgnoreCase(String email);
}
