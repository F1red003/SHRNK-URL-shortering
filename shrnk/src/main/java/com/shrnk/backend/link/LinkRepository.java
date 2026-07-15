package com.shrnk.backend.link;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LinkRepository extends JpaRepository<Link, Long> {

    Optional<Link> findByShortCode(String shortCode);

    boolean existsByShortCode(String shortCode);

    List<Link> findByUser_IdOrderByCreatedAtDesc(Long userId);

    Optional<Link> findByIdAndUser_Id(Long id, Long userId);
}
