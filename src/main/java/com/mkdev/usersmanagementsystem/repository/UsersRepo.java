package com.mkdev.usersmanagementsystem.repository;


import com.mkdev.usersmanagementsystem.entity.OurUsers;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsersRepo  extends JpaRepository<OurUsers,Integer> {

    Optional<OurUsers> findByEmail(String email);
}
