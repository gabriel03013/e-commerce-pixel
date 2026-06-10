package com.example.ecommerce.database.repository;

import com.example.ecommerce.domain.user.User;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    UserDetails findByEmail(String email);
    Optional<User> findUserByEmail(String email);

    @Modifying
    @Transactional
    @Query("UPDATE Users e SET e.status = 'active' WHERE e.email = :email")
    int activateByEmail(@Param("email") String email);
}
