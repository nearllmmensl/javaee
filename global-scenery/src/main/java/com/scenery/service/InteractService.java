package com.scenery.service;

import com.scenery.entity.Comment;
import com.scenery.entity.Favorite;
import com.scenery.entity.LikeRecord;
import com.scenery.entity.Photo;
import com.scenery.entity.User;
import com.scenery.repository.CommentRepository;
import com.scenery.repository.FavoriteRepository;
import com.scenery.repository.LikeRecordRepository;
import com.scenery.repository.PhotoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InteractService {

    private final CommentRepository commentRepository;
    private final LikeRecordRepository likeRecordRepository;
    private final FavoriteRepository favoriteRepository;
    private final PhotoRepository photoRepository;

    @Transactional
    public Comment addComment(Long photoId, User user, String content) {
        if (content == null || content.isBlank()) return null;
        Photo photo = photoRepository.findById(photoId).orElseThrow();
        Comment comment = new Comment();
        comment.setPhoto(photo);
        comment.setUser(user);
        comment.setContent(content.trim());
        return commentRepository.save(comment);
    }

    public List<Comment> listComments(Long photoId) {
        return commentRepository.findByPhotoIdOrderByCreateTimeDesc(photoId);
    }

    @Transactional
    public boolean toggleLike(Long photoId, User user) {
        boolean liked = likeRecordRepository.existsByUserIdAndPhotoId(user.getId(), photoId);
        if (liked) {
            likeRecordRepository.deleteByUserIdAndPhotoId(user.getId(), photoId);
            photoRepository.findById(photoId).ifPresent(p -> {
                p.setLikeCount(Math.max(0, (p.getLikeCount() == null ? 0 : p.getLikeCount()) - 1));
                photoRepository.save(p);
            });
            return false;
        } else {
            Photo photo = photoRepository.findById(photoId).orElseThrow();
            LikeRecord record = new LikeRecord();
            record.setUser(user);
            record.setPhoto(photo);
            likeRecordRepository.save(record);
            photo.setLikeCount((photo.getLikeCount() == null ? 0 : photo.getLikeCount()) + 1);
            photoRepository.save(photo);
            return true;
        }
    }

    public boolean isLiked(Long photoId, User user) {
        if (user == null) return false;
        return likeRecordRepository.existsByUserIdAndPhotoId(user.getId(), photoId);
    }

    @Transactional
    public boolean toggleFavorite(Long photoId, User user) {
        boolean fav = favoriteRepository.existsByUserIdAndPhotoId(user.getId(), photoId);
        if (fav) {
            favoriteRepository.deleteByUserIdAndPhotoId(user.getId(), photoId);
            return false;
        } else {
            Photo photo = photoRepository.findById(photoId).orElseThrow();
            Favorite favorite = new Favorite();
            favorite.setUser(user);
            favorite.setPhoto(photo);
            favoriteRepository.save(favorite);
            return true;
        }
    }

    public boolean isFavorited(Long photoId, User user) {
        if (user == null) return false;
        return favoriteRepository.existsByUserIdAndPhotoId(user.getId(), photoId);
    }
}
