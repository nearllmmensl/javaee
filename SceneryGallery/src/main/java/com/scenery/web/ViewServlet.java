package com.scenery.web;

import com.scenery.store.PhotoStore;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

/**
 * 分类统计与相册聚合接口。
 */
@WebServlet(urlPatterns = {"/api/categories", "/api/albums"})
public class ViewServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String path = request.getServletPath();
        if ("/api/albums".equals(path)) {
            albums(response);
        } else {
            categories(response);
        }
    }

    private void categories(HttpServletResponse response) throws IOException {
        PhotoStore store = PhotoStore.getInstance();
        Map<String, Integer> counts = store.categoryCounts();
        StringBuilder json = new StringBuilder("{\"ok\":true,\"total\":")
                .append(store.size()).append(",\"categories\":[");
        int index = 0;
        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            if (index++ > 0) {
                json.append(',');
            }
            json.append("{\"name\":\"").append(JsonUtil.escape(entry.getKey()))
                    .append("\",\"count\":").append(entry.getValue()).append('}');
        }
        json.append("]}");
        JsonUtil.write(response, 200, json.toString());
    }

    private void albums(HttpServletResponse response) throws IOException {
        PhotoStore store = PhotoStore.getInstance();
        StringBuilder json = new StringBuilder("{\"ok\":true,\"albums\":[");
        int index = 0;
        for (PhotoStore.Album album : store.albums()) {
            if (index++ > 0) {
                json.append(',');
            }
            json.append("{\"name\":\"").append(JsonUtil.escape(album.name))
                    .append("\",\"category\":\"").append(JsonUtil.escape(album.category))
                    .append("\",\"count\":").append(album.count)
                    .append(",\"coverUrl\":\"api/image/").append(JsonUtil.escape(album.coverId))
                    .append("\"}");
        }
        json.append("]}");
        JsonUtil.write(response, 200, json.toString());
    }
}
