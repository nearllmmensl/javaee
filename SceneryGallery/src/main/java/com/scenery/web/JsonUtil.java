package com.scenery.web;

import com.scenery.model.Photo;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 轻量 JSON 拼装工具，避免为演示项目引入额外依赖。
 */
final class JsonUtil {

    private JsonUtil() {
    }

    static void write(HttpServletResponse response, int status, String json) throws IOException {
        response.setStatus(status);
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json; charset=UTF-8");
        response.setHeader("Cache-Control", "no-store");
        response.getWriter().write(json);
    }

    static void error(HttpServletResponse response, int status, String message) throws IOException {
        write(response, status, "{\"ok\":false,\"message\":\"" + escape(message) + "\"}");
    }

    static String photo(Photo photo) {
        StringBuilder sb = new StringBuilder("{");
        sb.append("\"id\":\"").append(escape(photo.getId())).append("\",")
                .append("\"title\":\"").append(escape(photo.getTitle())).append("\",")
                .append("\"location\":\"").append(escape(photo.getLocation())).append("\",")
                .append("\"category\":\"").append(escape(photo.getCategory())).append("\",")
                .append("\"album\":\"").append(escape(photo.getAlbum())).append("\",")
                .append("\"tags\":\"").append(escape(photo.getTags())).append("\",")
                .append("\"description\":\"").append(escape(photo.getDescription())).append("\",")
                .append("\"uploader\":\"").append(escape(photo.getUploader())).append("\",")
                .append("\"uploadTime\":\"").append(escape(photo.getUploadTime())).append("\",")
                .append("\"size\":").append(photo.getSize()).append(',')
                .append("\"url\":\"api/image/").append(escape(photo.getId())).append("\"}");
        return sb.toString();
    }

    static String escape(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(value.length() + 16);
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '"':
                    sb.append("\\\"");
                    break;
                case '\\':
                    sb.append("\\\\");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                case '\t':
                    sb.append("\\t");
                    break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        return sb.toString();
    }
}
