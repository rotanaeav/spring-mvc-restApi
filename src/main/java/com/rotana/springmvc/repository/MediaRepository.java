package com.rotana.springmvc.repository;

import com.rotana.springmvc.domain.Media;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MediaRepository extends JpaRepository<Media, Long> {
}
