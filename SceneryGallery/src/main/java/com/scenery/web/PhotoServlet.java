package com.scenery.web;

import com.scenery.model.Photo;
import com.scenery.store.PhotoStore;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * 图片检索接口：支持关键词（标题/地点/相册/标签/描述）与分类过滤。
 */
@WebServlet("/api/photos")
public class PhotoServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String keyword = request.getParameter("keyword");
        String category = request.getParameter("category");
        List<Photo> photos = PhotoStore.getInstance().search(keyword, category);
        StringBuilder json = new StringBuilder("{\"ok\":true,\"total\":")
                .append(photos.size()).append(",\"photos\":[");
        for (int i = 0; i < photos.size(); i++) {
            if (i > 0) {
                json.append(',');
            }
            json.append(JsonUtil.photo(photos.get(i)));
        }
        json.append("]}");
        JsonUtil.write(response, 200, json.toString());
    }
}
