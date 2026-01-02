package com.oop.web.webrekomendasifilmeditedv1.web;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public abstract class BaseServlet extends HttpServlet {

    /** Mengirim data JSON ke client. */
    protected void kirimJson(HttpServletResponse response, String body) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(body);
    }

    /** Mengirim pesan error dalam format JSON. */
    protected void kirimError(HttpServletResponse response, int kode, String pesan) throws IOException {
        response.setStatus(kode);
        kirimJson(response, "{\"sukses\":false,\"pesan\":\"" +
                pesan.replace("\"", "\\\"") + "\"}");
    }
}
