package com.emmanuel.biblegame.repositories;

import com.emmanuel.biblegame.entities.Profile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProfileRepository extends JpaRepository<Profile, Long> {
}
