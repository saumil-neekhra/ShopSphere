package com.shopsphere.auth.repository;

import com.shopsphere.auth.model.User;
import com.shopsphere.common.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findFirstByEmailContainingIgnoreCase(String email);
    long countByRole(Role role);
}
