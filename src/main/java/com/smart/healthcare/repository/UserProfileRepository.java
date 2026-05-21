package com.smart.healthcare.repository;

import com.smart.healthcare.entity.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserProfileRepository extends JpaRepository<UserProfile , Long> {

}
