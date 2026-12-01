package com.scenery.repository;

import com.scenery.entity.LikeRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LikeRecordRepository extends JpaRepository<LikeRecord, Long> {

    boolean existsByUserIdAndPhotoId(Long userId, Long photoId);

    void deleteByUserIdAndPhotoId(Long userId, Long photoId);
}
