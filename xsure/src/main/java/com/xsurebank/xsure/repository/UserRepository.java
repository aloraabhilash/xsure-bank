package com.xsurebank.xsure.repository;

import com.xsurebank.xsure.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

// This interface manipulates DB table - users (Mapped to entity - User), whose PK is long (id)
public interface UserRepository extends JpaRepository<User, Long> {

    Boolean existsByEmail(String email);

    Boolean existsByAccountNumber(String accountNumber);

    User findByAccountNumber(String accountNumber);
}
