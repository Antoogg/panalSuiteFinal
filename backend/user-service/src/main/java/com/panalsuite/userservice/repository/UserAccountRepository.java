package com.panalsuite.userservice.repository;

import com.panalsuite.userservice.model.Role;
import com.panalsuite.userservice.model.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserAccountRepository extends JpaRepository<UserAccount, String> {

    Optional<UserAccount> findByEmailIgnoreCase(String email);

    List<UserAccount> findByRole(Role role);
}
