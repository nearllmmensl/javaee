package com.scenery.store;

import com.scenery.model.Photo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 内存版图片仓库：负责保存、分类聚合、相册聚合与关键词检索。
 */
public final class PhotoStore {

    /** 预置分类，上传时只能从中选择，避免脏数据。 */
    public static final List<String> CATEGORIES = Arrays.asList(
            "山川", "海洋", "森林", "沙漠", "极地", "湖泊");

    public static final long MAX_FILE_SIZE = 5L * 1024 * 1024;

    private static final PhotoStore INSTANCE = new PhotoStore();

    private final Map<String, Photo> photos = new ConcurrentHashMap<String, Photo>();
    private final AtomicInteger sequence = new AtomicInteger(1000);
    private final AtomicLong totalBytes = new AtomicLong();

    private PhotoStore() {
    }

    public static PhotoStore getInstance() {
        return INSTANCE;
    }

    /** 新增图片，分配自增编号。 */
    public Photo add(Photo photo) {
        String id = "P" + sequence.incrementAndGet();
        photo.setId(id);
        photos.put(id, photo);
        totalBytes.addAndGet(photo.getSize());
        return photo;
    }

    public Photo findById(String id) {
        return photos.get(id);
    }

    public int size() {
        return photos.size();
    }

    public long getTotalBytes() {
        return totalBytes.get();
    }

    /**
     * 按关键词与分类过滤。关键词匹配标题、地点、相册、标签和描述。
     */
    public List<Photo> search(String keyword, String category) {
        String kw = normalize(keyword);
        String cat = normalize(category);
        List<Photo> result = new ArrayList<Photo>();
        for (Photo photo : photos.values()) {
            if (!cat.isEmpty() && !cat.equals(photo.getCategory())) {
                continue;
            }
            if (!kw.isEmpty() && !matches(photo, kw)) {
                continue;
            }
            result.add(photo);
        }
        result.sort((a, b) -> b.getUploadTime().compareTo(a.getUploadTime()));
        return result;
    }

    private boolean matches(Photo photo, String keyword) {
        return normalize(photo.getTitle()).contains(keyword)
                || normalize(photo.getLocation()).contains(keyword)
                || normalize(photo.getAlbum()).contains(keyword)
                || normalize(photo.getTags()).contains(keyword)
                || normalize(photo.getDescription()).contains(keyword);
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    /** 各分类图片数量，按预置顺序返回。 */
    public Map<String, Integer> categoryCounts() {
        Map<String, Integer> counts = new LinkedHashMap<String, Integer>();
        for (String category : CATEGORIES) {
            counts.put(category, 0);
        }
        for (Photo photo : photos.values()) {
            Integer current = counts.get(photo.getCategory());
            counts.put(photo.getCategory(), current == null ? 1 : current + 1);
        }
        return counts;
    }

    /** 相册聚合：同名相册归为一组，取最新一张作为封面。 */
    public List<Album> albums() {
        Map<String, Album> grouped = new HashMap<String, Album>();
        for (Photo photo : photos.values()) {
            String name = photo.getAlbum();
            if (name == null || name.trim().isEmpty()) {
                name = photo.getCategory() + "精选";
            }
            Album album = grouped.get(name);
            if (album == null) {
                album = new Album(name, photo.getCategory());
                grouped.put(name, album);
            }
            album.count++;
            if (album.coverId == null
                    || photo.getUploadTime().compareTo(album.coverTime) > 0) {
                album.coverId = photo.getId();
                album.coverTime = photo.getUploadTime();
            }
        }
        List<Album> list = new ArrayList<Album>(grouped.values());
        list.sort((a, b) -> b.count - a.count);
        return list;
    }

    /** 标签去重并保留输入顺序，最多 5 个。 */
    public static String normalizeTags(String raw) {
        if (raw == null) {
            return "";
        }
        Set<String> tags = new LinkedHashSet<String>();
        for (String part : raw.split("[,，;；\\s]+")) {
            String tag = part.trim();
            if (!tag.isEmpty()) {
                tags.add(tag);
            }
            if (tags.size() >= 5) {
                break;
            }
        }
        return String.join(",", tags);
    }

    /** 相册视图对象。 */
    public static class Album {
        public final String name;
        public final String category;
        public int count;
        public String coverId;
        public String coverTime = "";

        Album(String name, String category) {
            this.name = name;
            this.category = category;
        }
    }
}
