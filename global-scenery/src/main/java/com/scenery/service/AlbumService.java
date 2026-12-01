package com.scenery.service;

import com.scenery.entity.Album;
import com.scenery.entity.Photo;
import com.scenery.entity.User;
import com.scenery.repository.AlbumRepository;
import com.scenery.repository.PhotoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AlbumService {

    private final AlbumRepository albumRepository;
    private final PhotoRepository photoRepository;

    @Transactional
    public Album create(String title, String description, User owner) {
        Album album = new Album();
        album.setTitle(title);
        album.setDescription(description);
        album.setOwner(owner);
        album.setIsPublic(true);
        return albumRepository.save(album);
    }

    public Page<Album> browsePublic(int page, int size) {
        return albumRepository.findByIsPublicTrueOrderByCreateTimeDesc(PageRequest.of(page, size));
    }

    public Page<Album> myAlbums(User owner, int page, int size) {
        return albumRepository.findByOwnerIdOrderByCreateTimeDesc(owner.getId(), PageRequest.of(page, size));
    }

    public Album getById(Long id) {
        return albumRepository.findById(id).orElse(null);
    }

    @Transactional
    public void addPhoto(Long albumId, Long photoId, User owner) {
        Album album = albumRepository.findById(albumId).orElseThrow();
        if (!album.getOwner().getId().equals(owner.getId())) return;
        Photo photo = photoRepository.findById(photoId).orElseThrow();
        if (!album.getPhotos().contains(photo)) {
            album.getPhotos().add(photo);
            if (album.getCoverUrl() == null) {
                album.setCoverUrl(photo.getThumbnailUrl());
            }
            albumRepository.save(album);
        }
    }
}
