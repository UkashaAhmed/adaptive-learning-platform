package com.adaptivelearning.users.repository;

import com.adaptivelearning.models.entity.User;
import com.adaptivelearning.models.enums.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByEmail(String email);
    
    Optional<User> findByEmailAndActiveTrue(String email);
    
    List<User> findByRole(UserRole role);
    
    List<User> findByActiveTrue();
    
    boolean existsByEmail(String email);
}