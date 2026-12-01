package com.scenery.web;

import com.scenery.model.Photo;
import com.scenery.store.PhotoStore;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;

/**
 * 图片二进制输出接口，图片存放于内存，按 id 读取。
 */
@WebServlet("/api/image/*")
public class ImageServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String pathInfo = request.getPathInfo();
        String id = pathInfo == null ? "" : pathInfo.replace("/", "").trim();
        Photo photo = PhotoStore.getInstance().findById(id);
        if (photo == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        response.setContentType(photo.getContentType());
        response.setContentLength(photo.getData().length);
        response.setHeader("Cache-Control", "max-age=600");
        try (OutputStream out = response.getOutputStream()) {
            out.write(photo.getData());
        }
    }
}
