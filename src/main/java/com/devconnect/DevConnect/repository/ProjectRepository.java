package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {
    @Query("select distinct p from Project p join p.techStack s where lower(s.name) = lower(:skill)")
    List<Project> findDistinctByTechStackSkillName(@Param("skill") String skill);

    @Query("select distinct p from Project p left join p.members m where p.owner.developerId = :developerId or m.developer.developerId = :developerId")
    List<Project> findDistinctByDeveloperId(@Param("developerId") Long developerId);
}
