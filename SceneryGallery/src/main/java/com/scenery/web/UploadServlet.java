package com.scenery.web;

import com.scenery.model.Photo;
import com.scenery.store.PhotoStore;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 图片上传接口：校验标题、分类、上传人、文件类型与大小，成功后返回图片元数据。
 */
@WebServlet("/api/upload")
@MultipartConfig(maxFileSize = PhotoStore.MAX_FILE_SIZE, maxRequestSize = PhotoStore.MAX_FILE_SIZE + 1024 * 1024)
public class UploadServlet extends HttpServlet {

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        String title = trim(request.getParameter("title"));
        if (title.isEmpty()) {
            JsonUtil.error(response, 400, "标题不能为空");
            return;
        }
        if (title.length() > 60) {
            JsonUtil.error(response, 400, "标题长度不能超过 60 个字符");
            return;
        }

        String category = trim(request.getParameter("category"));
        if (!PhotoStore.CATEGORIES.contains(category)) {
            JsonUtil.error(response, 400, "分类必须是：" + String.join("、", PhotoStore.CATEGORIES));
            return;
        }

        String uploader = trim(request.getParameter("uploader"));
        if (uploader.isEmpty()) {
            JsonUtil.error(response, 400, "上传人不能为空");
            return;
        }
        if (uploader.length() > 30) {
            JsonUtil.error(response, 400, "上传人长度不能超过 30 个字符");
            return;
        }

        String location = trim(request.getParameter("location"));
        if (location.length() > 60) {
            JsonUtil.error(response, 400, "拍摄地点长度不能超过 60 个字符");
            return;
        }

        String album = trim(request.getParameter("album"));
        if (album.isEmpty()) {
            album = category + "精选";
        }
        if (album.length() > 40) {
            JsonUtil.error(response, 400, "相册名称长度不能超过 40 个字符");
            return;
        }

        String description = trim(request.getParameter("description"));
        if (description.length() > 200) {
            JsonUtil.error(response, 400, "描述长度不能超过 200 个字符");
            return;
        }

        Part part = request.getPart("file");
        if (part == null || part.getSize() == 0) {
            JsonUtil.error(response, 400, "请选择要上传的图片");
            return;
        }
        if (part.getSize() > PhotoStore.MAX_FILE_SIZE) {
            JsonUtil.error(response, 400, "图片不能超过 5MB");
            return;
        }
        String contentType = part.getContentType();
        if (contentType == null || !contentType.toLowerCase().startsWith("image/")) {
            JsonUtil.error(response, 400, "只允许上传图片文件");
            return;
        }

        byte[] content = readAll(part);
        if (content.length == 0) {
            JsonUtil.error(response, 400, "图片内容为空");
            return;
        }

        Photo photo = new Photo();
        photo.setTitle(title);
        photo.setLocation(location);
        photo.setCategory(category);
        photo.setAlbum(album);
        photo.setTags(PhotoStore.normalizeTags(request.getParameter("tags")));
        photo.setDescription(description);
        photo.setUploader(uploader);
        photo.setContentType(contentType);
        photo.setFileName(part.getSubmittedFileName());
        photo.setSize(content.length);
        photo.setUploadTime(TIME_FORMAT.format(LocalDateTime.now()));
        photo.setData(content);

        Photo saved = PhotoStore.getInstance().add(photo);
        JsonUtil.write(response, 200,
                "{\"ok\":true,\"message\":\"上传成功\",\"photo\":" + JsonUtil.photo(saved) + "}");
    }

    private byte[] readAll(Part part) throws IOException {
        try (InputStream in = part.getInputStream();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int len;
            while ((len = in.read(buffer)) != -1) {
                out.write(buffer, 0, len);
            }
            return out.toByteArray();
        }
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
