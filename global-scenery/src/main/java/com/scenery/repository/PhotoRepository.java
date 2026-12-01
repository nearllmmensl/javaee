package com.scenery.repository;

import com.scenery.entity.Photo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PhotoRepository extends JpaRepository<Photo, Long> {

    Page<Photo> findByIsPublicTrueOrderByCreateTimeDesc(Pageable pageable);

    Page<Photo> findByIsPublicTrueOrderByViewCountDesc(Pageable pageable);

    Page<Photo> findByIsPublicTrueAndCategoryId(Long categoryId, Pageable pageable);

    Page<Photo> findByIsPublicTrueAndRegionId(Long regionId, Pageable pageable);

    Page<Photo> findByUploaderId(Long uploaderId, Pageable pageable);

    @Query("SELECT p FROM Photo p LEFT JOIN p.tags t WHERE p.isPublic = true " +
           "AND (LOWER(p.title) LIKE LOWER(CONCAT('%', :kw, '%')) " +
           "OR LOWER(p.description) LIKE LOWER(CONCAT('%', :kw, '%')) " +
           "OR LOWER(t.name) LIKE LOWER(CONCAT('%', :kw, '%')))")
    Page<Photo> searchByKeyword(@Param("kw") String keyword, Pageable pageable);

    Long countByIsPublicTrue();
}
