package com.oop.web.webrekomendasifilmeditedv1.web;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.oop.web.webrekomendasifilmeditedv1.model.Film;
import com.oop.web.webrekomendasifilmeditedv1.repositori.FilmRepository;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/** API film rating tertinggi */
@WebServlet("/api/top")
public class TopFilmServlet extends BaseServlet {

    private final FilmRepository repositori = new FilmRepository();
    private final Gson gson = new GsonBuilder().create();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {

        // Ambil top 20 film
        List<Film> data = repositori.ambilFilmTeratas(20);

        // Ubah ke format JSON
        List<FilmDTO> dtos = data.stream().map(FilmDTO::dariModel).collect(Collectors.toList());

        // Kirim ke client
        kirimJson(resp, gson.toJson(dtos));
    }

    /** Format data untuk web */
    static class FilmDTO {
        long id;
        String title;
        String genre;
        double rating;
        int releaseYear;
        String description;
        String posterUrl;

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
