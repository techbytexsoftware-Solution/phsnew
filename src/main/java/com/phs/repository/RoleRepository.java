package com.phs.repository;

import com.phs.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Role findByName(String roleUser);

    boolean existsByName(String roleAdmin);
}
