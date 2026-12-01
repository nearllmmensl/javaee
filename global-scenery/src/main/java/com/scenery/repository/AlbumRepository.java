package com.scenery.repository;

import com.scenery.entity.Album;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AlbumRepository extends JpaRepository<Album, Long> {

    Page<Album> findByIsPublicTrueOrderByCreateTimeDesc(Pageable pageable);

    Page<Album> findByOwnerIdOrderByCreateTimeDesc(Long ownerId, Pageable pageable);
}
