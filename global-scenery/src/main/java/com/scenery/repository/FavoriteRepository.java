package com.scenery.repository;

import com.scenery.entity.Favorite;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FavoriteRepository extends JpaRepository<Favorite, Long> {

    Optional<Favorite> findByUserIdAndPhotoId(Long userId, Long photoId);

    boolean existsByUserIdAndPhotoId(Long userId, Long photoId);

    void deleteByUserIdAndPhotoId(Long userId, Long photoId);

    Page<Favorite> findByUserIdOrderByCreateTimeDesc(Long userId, Pageable pageable);
}
