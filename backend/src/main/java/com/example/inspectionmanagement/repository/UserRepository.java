
package com.example.inspectionmanagement.repository;


import com.example.inspectionmanagement.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByRole(com.example.inspectionmanagement.enums.Role role);


    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    long countByRoleAndActiveTrue(
            com.example.inspectionmanagement.enums.Role role);
}
