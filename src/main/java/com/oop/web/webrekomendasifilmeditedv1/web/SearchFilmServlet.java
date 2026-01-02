package com.oop.web.webrekomendasifilmeditedv1.web;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.oop.web.webrekomendasifilmeditedv1.model.Film;
import com.oop.web.webrekomendasifilmeditedv1.repositori.FilmRepository;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@WebServlet("/api/search")
public class SearchFilmServlet extends HttpServlet {

    // Mengambil data film dari database
    private final FilmRepository repositori = new FilmRepository();

    // Mengubah data menjadi format JSON
    private final Gson gson = new GsonBuilder().create();

    /**
     * Menangani permintaan pencarian film dari pengguna.
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {

        resp.setContentType("application/json;charset=UTF-8");

        try {
            // Mengambil input dari pengguna
            String kataKunci = req.getParameter("query");
            if (kataKunci != null) kataKunci = kataKunci.trim();

            String genre = req.getParameter("genre");
            if (genre != null) genre = genre.trim();

            String sort = req.getParameter("sort");
            if (sort != null) sort = sort.trim();

            // Mengubah input rating ke angka
            Double ratingMin = null;
            String ratingStr = req.getParameter("min_rating");
            if (ratingStr != null && !ratingStr.isBlank()) {
                try {
                    ratingMin = Double.parseDouble(ratingStr.trim());
                } catch (NumberFormatException ignored) {}
            }

            // Mengubah input tahun minimum ke angka
            Integer tahunMin = null;
            String tahunMinStr = req.getParameter("year_min");
            if (tahunMinStr != null && !tahunMinStr.isBlank()) {
                try {
                    tahunMin = Integer.parseInt(tahunMinStr.trim());
                } catch (NumberFormatException ignored) {}
            }

            // Mengubah input tahun maksimum ke angka
            Integer tahunMax = null;
            String tahunMaxStr = req.getParameter("year_max");
            if (tahunMaxStr != null && !tahunMaxStr.isBlank()) {
                try {
                    tahunMax = Integer.parseInt(tahunMaxStr.trim());
                } catch (NumberFormatException ignored) {}
            }

            // Mencari film sesuai input pengguna
            List<Film> hasil = repositori.cariFilm(
                    kataKunci, genre, ratingMin, tahunMin, tahunMax, sort
            );

            // Menyesuaikan format data agar siap ditampilkan di website
            List<FilmDTO> dtos = hasil.stream()
                    .map(FilmDTO::dariModel)
                    .collect(Collectors.toList());

            // Mengirim hasil pencarian ke frontend
            resp.getWriter().write(gson.toJson(dtos));

        } catch (Exception ex) {

            // Mengirim pesan error jika terjadi masalah
            resp.setStatus(400);
            String pesan = ex.getMessage() == null ? "Terjadi kesalahan." : ex.getMessage();
            resp.getWriter().write(
                    "{\"ok\":false,\"error\":\"" + pesan.replace("\"","\\\"") + "\"}"
            );
        }
    }

    // ===== format data untuk web =====

    /**
     * Format data film khusus untuk ditampilkan di website.
     */
    static class FilmDTO {
        long   id;
        String title;
        String genre;
        double rating;
        int    releaseYear;
        String description;
        String posterUrl;

        /**
         * Menyalin data film agar siap ditampilkan di web.
         */
        static FilmDTO dariModel(Film f) {
            FilmDTO d = new FilmDTO();
            d.id = f.getId();
            d.title = f.getJudul();
            d.genre = f.getGenre();
            d.rating = f.getRating();
            d.releaseYear = f.getTahunRilis();
            d.description = f.getDeskripsi();
            d.posterUrl = f.getPosterUrl();
            return d;
        }
    }
}
