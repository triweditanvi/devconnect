package com.devconnect.devconnect.repository;

import com.devconnect.devconnect.model.Group;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GroupRepository extends JpaRepository<Group, Long> {

    List<Group> findAllByOrderByCreatedAtDesc();
}