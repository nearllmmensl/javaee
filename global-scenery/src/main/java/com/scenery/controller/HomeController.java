package com.scenery.controller;

import com.scenery.repository.AlbumRepository;
import com.scenery.repository.PhotoRepository;
import com.scenery.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final PhotoRepository photoRepository;
    private final UserRepository userRepository;
    private final AlbumRepository albumRepository;

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("title", "全球自然美景展示站");
        model.addAttribute("photoCount", photoRepository.countByIsPublicTrue());
        model.addAttribute("userCount", userRepository.count());
        model.addAttribute("albumCount", albumRepository.count());
        model.addAttribute("latestPhotos", photoRepository
                .findByIsPublicTrueOrderByCreateTimeDesc(PageRequest.of(0, 8)).getContent());
        model.addAttribute("hotPhotos", photoRepository
                .findByIsPublicTrueOrderByViewCountDesc(PageRequest.of(0, 8)).getContent());
        return "home";
    }
}
