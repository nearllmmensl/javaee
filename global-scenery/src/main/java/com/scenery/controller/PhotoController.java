package com.scenery.controller;

import com.scenery.entity.Photo;
import com.scenery.entity.User;
import com.scenery.repository.AlbumRepository;
import com.scenery.repository.UserRepository;
import com.scenery.service.AlbumService;
import com.scenery.service.InteractService;
import com.scenery.service.PhotoService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping
public class PhotoController {

    private final PhotoService photoService;
    private final InteractService interactService;
    private final AlbumService albumService;
    private final UserRepository userRepository;
    private final AlbumRepository albumRepository;

    private User getCurrentUser(HttpSession session) {
        Object o = session.getAttribute("currentUser");
        if (o instanceof User u) return u;
        return null;
    }

    @GetMapping("/explore")
    public String explore(@RequestParam(defaultValue = "0") int page,
                          @RequestParam(defaultValue = "12") int size,
                          Model model) {
        Page<Photo> photos = photoService.browsePublic(page, size);
        model.addAttribute("photos", photos);
        model.addAttribute("natureTypes", photoService.findNatureTypes());
        model.addAttribute("regions", photoService.findRegions());
        model.addAttribute("tags", photoService.findAllTags());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", photos.getTotalPages());
        return "explore";
    }

    @GetMapping("/categories")
    public String categories(Model model) {
        model.addAttribute("natureTypes", photoService.findNatureTypes());
        model.addAttribute("regions", photoService.findRegions());
        return "categories";
    }

    @GetMapping("/categories/nature/{id}")
    public String byNature(@PathVariable Long id,
                           @RequestParam(defaultValue = "0") int page,
                           Model model) {
        Page<Photo> photos = photoService.browseByCategory(id, page, 12);
        model.addAttribute("photos", photos);
        model.addAttribute("natureTypes", photoService.findNatureTypes());
        model.addAttribute("regions", photoService.findRegions());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", photos.getTotalPages());
        model.addAttribute("filterType", "nature");
        model.addAttribute("filterId", id);
        return "explore";
    }

    @GetMapping("/categories/region/{id}")
    public String byRegion(@PathVariable Long id,
                           @RequestParam(defaultValue = "0") int page,
                           Model model) {
        Page<Photo> photos = photoService.browseByRegion(id, page, 12);
        model.addAttribute("photos", photos);
        model.addAttribute("natureTypes", photoService.findNatureTypes());
        model.addAttribute("regions", photoService.findRegions());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", photos.getTotalPages());
        model.addAttribute("filterType", "region");
        model.addAttribute("filterId", id);
        return "explore";
    }

    @GetMapping("/search")
    public String search(@RequestParam String q,
                         @RequestParam(defaultValue = "0") int page,
                         Model model) {
        Page<Photo> photos = photoService.search(q, page, 12);
        model.addAttribute("photos", photos);
        model.addAttribute("keyword", q);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", photos.getTotalPages());
        model.addAttribute("natureTypes", photoService.findNatureTypes());
        model.addAttribute("regions", photoService.findRegions());
        return "explore";
    }

    @GetMapping("/photo/detail/{id}")
    public String detail(@PathVariable Long id, Model model, HttpSession session) {
        Photo photo = photoService.getById(id);
        if (photo == null) return "redirect:/";
        photoService.incrementView(id);
        User user = getCurrentUser(session);
        model.addAttribute("photo", photo);
        model.addAttribute("comments", interactService.listComments(id));
        model.addAttribute("liked", interactService.isLiked(id, user));
        model.addAttribute("favorited", interactService.isFavorited(id, user));
        model.addAttribute("myAlbums", user == null ? java.util.Collections.emptyList()
                : albumService.myAlbums(user, 0, 100).getContent());
        return "photo-detail";
    }

    @PostMapping("/photo/{id}/comment")
    public String addComment(@PathVariable Long id,
                             @RequestParam String content,
                             HttpSession session,
                             RedirectAttributes ra) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/auth/login";
        try {
            interactService.addComment(id, user, content);
        } catch (Exception e) {
            ra.addFlashAttribute("error", "评论失败：" + e.getMessage());
        }
        return "redirect:/photo/detail/" + id;
    }

    @PostMapping("/photo/{id}/like")
    public String like(@PathVariable Long id, HttpSession session) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/auth/login";
        interactService.toggleLike(id, user);
        return "redirect:/photo/detail/" + id;
    }

    @PostMapping("/photo/{id}/favorite")
    public String favorite(@PathVariable Long id, HttpSession session) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/auth/login";
        interactService.toggleFavorite(id, user);
        return "redirect:/photo/detail/" + id;
    }

    @GetMapping("/photo/upload")
    public String uploadForm(Model model) {
        model.addAttribute("natureTypes", photoService.findNatureTypes());
        model.addAttribute("regions", photoService.findRegions());
        model.addAttribute("tags", photoService.findAllTags());
        return "photo-upload";
    }

    @PostMapping("/photo/upload")
    public String doUpload(@RequestParam String title,
                           @RequestParam(required = false) String description,
                           @RequestParam(required = false) Long categoryId,
                           @RequestParam(required = false) Long regionId,
                           @RequestParam(required = false) String tags,
                           @RequestParam("file") MultipartFile file,
                           HttpSession session,
                           RedirectAttributes ra) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/auth/login";

        if (file == null || file.isEmpty()) {
            ra.addFlashAttribute("error", "请选择要上传的图片");
            return "redirect:/photo/upload";
        }
        if (title == null || title.isBlank()) {
            ra.addFlashAttribute("error", "请填写标题");
            return "redirect:/photo/upload";
        }

        try {
            Photo photo = photoService.upload(title, description, categoryId, regionId,
                    tags, file, user);
            return "redirect:/photo/detail/" + photo.getId();
        } catch (Exception e) {
            ra.addFlashAttribute("error", "上传失败：" + e.getMessage());
            return "redirect:/photo/upload";
        }
    }

    @PostMapping("/photo/delete/{id}")
    public String delete(@PathVariable Long id, HttpSession session) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/auth/login";
        photoService.delete(id, user);
        return "redirect:/user/profile";
    }

    @GetMapping("/photo/my")
    public String myPhotos(@RequestParam(defaultValue = "0") int page,
                           Model model, HttpSession session) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/auth/login";
        Page<Photo> photos = photoService.getByUploader(user, page, 12);
        model.addAttribute("photos", photos);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", photos.getTotalPages());
        return "photo-my";
    }

    @GetMapping("/albums")
    public String albums(@RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("albums", albumService.browsePublic(page, 12).getContent());
        model.addAttribute("currentPage", page);
        return "albums";
    }

    @PostMapping("/album/create")
    public String createAlbum(@RequestParam String title,
                              @RequestParam(required = false) String description,
                              HttpSession session,
                              RedirectAttributes ra) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/auth/login";
        if (title == null || title.isBlank()) {
            ra.addFlashAttribute("error", "相册标题不能为空");
            return "redirect:/user/profile";
        }
        albumService.create(title.trim(), description, user);
        ra.addFlashAttribute("success", "相册创建成功");
        return "redirect:/user/profile";
    }

    @PostMapping("/album/{albumId}/add-photo")
    public String addToAlbum(@PathVariable Long albumId,
                             @RequestParam Long photoId,
                             HttpSession session) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/auth/login";
        albumService.addPhoto(albumId, photoId, user);
        return "redirect:/photo/detail/" + photoId;
    }
}
