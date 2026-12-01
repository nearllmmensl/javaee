package com.scenery.service;

import com.scenery.entity.Category;
import com.scenery.entity.Photo;
import com.scenery.entity.Tag;
import com.scenery.entity.User;
import com.scenery.repository.CategoryRepository;
import com.scenery.repository.PhotoRepository;
import com.scenery.repository.TagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PhotoService {

    private final PhotoRepository photoRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final FileStorageService fileStorageService;

    @Transactional
    public Photo upload(String title, String description, Long categoryId, Long regionId,
                        String tagNames, MultipartFile file, User uploader) throws IOException {

        String originalUrl = fileStorageService.saveOriginal(file);
        String thumbUrl = fileStorageService.saveThumbnail(file);

        Photo photo = new Photo();
        photo.setTitle(title);
        photo.setDescription(description);
        photo.setOriginalUrl(originalUrl);
        photo.setThumbnailUrl(thumbUrl);
        photo.setUploader(uploader);
        photo.setIsPublic(true);
        photo.setViewCount(0);
        photo.setLikeCount(0);

        if (categoryId != null) {
            categoryRepository.findById(categoryId).ifPresent(photo::setCategory);
        }
        if (regionId != null) {
            categoryRepository.findById(regionId).ifPresent(photo::setRegion);
        }

        if (tagNames != null && !tagNames.isBlank()) {
            List<Tag> tags = new ArrayList<>();
            for (String name : tagNames.split(",")) {
                String trimmed = name.trim();
                if (!trimmed.isEmpty()) {
                    Tag tag = tagRepository.findByName(trimmed)
                            .orElseGet(() -> tagRepository.save(new Tag(null, trimmed)));
                    tags.add(tag);
                }
            }
            photo.setTags(tags);
        }

        return photoRepository.save(photo);
    }

    @Transactional
    public void incrementView(Long id) {
        photoRepository.findById(id).ifPresent(p -> {
            p.setViewCount((p.getViewCount() == null ? 0 : p.getViewCount()) + 1);
            photoRepository.save(p);
        });
    }

    public Photo getById(Long id) {
        return photoRepository.findById(id).orElse(null);
    }

    public Page<Photo> browsePublic(int page, int size) {
        return photoRepository.findByIsPublicTrueOrderByCreateTimeDesc(
                PageRequest.of(page, size));
    }

    public Page<Photo> browseByCategory(Long categoryId, int page, int size) {
        return photoRepository.findByIsPublicTrueAndCategoryId(categoryId,
                PageRequest.of(page, size));
    }

    public Page<Photo> browseByRegion(Long regionId, int page, int size) {
        return photoRepository.findByIsPublicTrueAndRegionId(regionId,
                PageRequest.of(page, size));
    }

    public Page<Photo> search(String keyword, int page, int size) {
        return photoRepository.searchByKeyword(keyword,
                PageRequest.of(page, size));
    }

    public Page<Photo> getByUploader(User uploader, int page, int size) {
        return photoRepository.findByUploaderId(uploader.getId(),
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createTime")));
    }

    @Transactional
    public void delete(Long id, User currentUser) {
        photoRepository.findById(id).ifPresent(photo -> {
            if (!photo.getUploader().getId().equals(currentUser.getId())) return;
            fileStorageService.deleteFile(photo.getOriginalUrl());
            fileStorageService.deleteFile(photo.getThumbnailUrl());
            photoRepository.delete(photo);
        });
    }

    public List<Category> findNatureTypes() {
        return categoryRepository.findByType("nature");
    }

    public List<Category> findRegions() {
        return categoryRepository.findByType("region");
    }

    public List<Tag> findAllTags() {
        return tagRepository.findAll();
    }
}
