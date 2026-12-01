package com.scenery.controller;

import com.scenery.entity.User;
import com.scenery.repository.AlbumRepository;
import com.scenery.repository.CommentRepository;
import com.scenery.repository.FavoriteRepository;
import com.scenery.repository.LikeRecordRepository;
import com.scenery.service.AlbumService;
import com.scenery.service.PhotoService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequiredArgsConstructor
@RequestMapping("/user")
public class UserController {

    private final PhotoService photoService;
    private final AlbumService albumService;
    private final AlbumRepository albumRepository;
    private final FavoriteRepository favoriteRepository;
    private final LikeRecordRepository likeRecordRepository;
    private final CommentRepository commentRepository;

    private User getCurrentUser(HttpSession session) {
        Object o = session.getAttribute("currentUser");
        if (o instanceof User u) return u;
        return null;
    }

    @GetMapping("/profile")
    public String profile(HttpSession session, Model model) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/auth/login";
        model.addAttribute("user", user);
        model.addAttribute("photoCount", photoService.getByUploader(user, 0, 1).getTotalElements());
        model.addAttribute("albumCount", albumRepository.findByOwnerIdOrderByCreateTimeDesc(user.getId(), PageRequest.of(0, 1)).getTotalElements());
        model.addAttribute("favoriteCount", favoriteRepository.findByUserIdOrderByCreateTimeDesc(user.getId(), PageRequest.of(0, 1)).getTotalElements());
        model.addAttribute("myAlbums", albumService.myAlbums(user, 0, 12).getContent());
        model.addAttribute("myFavorites", favoriteRepository.findByUserIdOrderByCreateTimeDesc(user.getId(), PageRequest.of(0, 12)).getContent());
        return "user-profile";
    }

    @GetMapping("/photos")
    public String myPhotos(HttpSession session, Model model) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/auth/login";
        return "redirect:/photo/my";
    }
}
