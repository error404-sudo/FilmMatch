package com.oop.web.webrekomendasifilmeditedv1.repositori;

import com.oop.web.webrekomendasifilmeditedv1.database.DatabaseConnection;
import com.oop.web.webrekomendasifilmeditedv1.model.Film;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository untuk mengakses tabel 'movies'.
 * Menyediakan fitur pencarian film + sorting + pengambilan film teratas.
 */
public class FilmRepository {

    /**
     * Mencari film berdasarkan berbagai filter:
     * - kata kunci judul
     * - genre
     * - rating minimum
     * - tahun rilis min & max
     * - pilihan urutkan (rating/tahun/id)
     *
     * Query dibuat secara dinamis tergantung parameter yang dikirim user.
     */
    public List<Film> cariFilm(String kataKunci, String genre, Double ratingMinimum,
                               Integer tahunMin, Integer tahunMax, String sort) {

        List<Film> hasil = new ArrayList<>();

        StringBuilder sql = new StringBuilder(
            "SELECT id, title, genre, rating, release_year, description, poster_url " +
            "FROM movies WHERE 1=1"
        );
        List<Object> params = new ArrayList<>();

        /** Pencarian */
        if (kataKunci != null && !kataKunci.isBlank()) {
            sql.append(" AND LOWER(title) LIKE ?");
            params.add("%" + kataKunci.trim().toLowerCase() + "%");
        }
        if (genre != null && !genre.isBlank()) {
            sql.append(" AND LOWER(genre) LIKE ?");
            params.add("%" + genre.trim().toLowerCase() + "%");
        }
        if (ratingMinimum != null) {
            sql.append(" AND rating >= ?");
            params.add(ratingMinimum);
        }
        if (tahunMin != null) {
            sql.append(" AND release_year >= ?");
            params.add(tahunMin);
        }
        if (tahunMax != null) {
            sql.append(" AND release_year <= ?");
            params.add(tahunMax);
        }

        /** Menormalkan input sort dan menentukan ORDER BY yang tepat. */
        String s = (sort == null) ? "" : sort.trim().toLowerCase();
        switch (s) {
            // Urutkan berdasarkan rating
            case "rating_asc":
            case "rating-low":
            case "rating-rendah":
            case "rating_rendah_ke_tinggi":
                sql.append(" ORDER BY rating ASC, release_year DESC");
                break;
            case "rating_desc":
            case "rating-high":
            case "rating-tinggi":
            case "rating_tinggi_ke_rendah":
                sql.append(" ORDER BY rating DESC, release_year DESC");
                break;

            // Urutkan berdasarkan tahun rilis
            case "tahun_asc":
            case "year_asc":
            case "release_asc":
            case "oldest":
            case "terlama":
                sql.append(" ORDER BY release_year ASC, rating DESC");
                break;
            case "tahun_desc":
            case "year_desc":
            case "release_desc":
            case "newest":
            case "terbaru":
                sql.append(" ORDER BY release_year DESC, rating DESC");
                break;

            // Urutkan berdasarkan ID
            case "id_asc":
                sql.append(" ORDER BY id ASC");
                break;
            case "id_desc":
                sql.append(" ORDER BY id DESC");
                break;

            /** Default: urutkan berdasarkan ID ASC. */
            default:
                sql.append(" ORDER BY id ASC");
        }

        /**
         * Eksekusi query:
         * - Mengisi parameter filter
         * - Membaca row hasil query
         * - Mengonversi ResultSet menjadi objek Film
         */
        try (Connection c = DatabaseConnection.getKoneksi();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(mappingFilm(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Kesalahan database (cariFilm): " + e.getMessage(), e);
        }

        return hasil;
    }

    /**
        menampilkan top 20
     */
    public List<Film> ambilFilmTeratas(int limit) {
        List<Film> hasil = new ArrayList<>();
        String sql = "SELECT id, title, genre, rating, release_year, description, poster_url " +
                     "FROM movies ORDER BY rating DESC, release_year DESC LIMIT ?";
        try (Connection c = DatabaseConnection.getKoneksi();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, limit);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(mappingFilm(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Kesalahan database (ambilFilmTeratas): " + e.getMessage(), e);
        }
        return hasil;
    }

    /**
     * Mengubah 1 baris data (ResultSet) menjadi objek Film.
     * Dipakai oleh semua method SELECT untuk menjaga konsistensi.
     */
    private Film mappingFilm(ResultSet rs) throws SQLException {
        Film f = new Film();
        f.setId(rs.getInt("id"));
        f.setJudul(rs.getString("title"));
        f.setGenre(rs.getString("genre"));
        f.setRating(rs.getDouble("rating"));
        f.setTahunRilis(rs.getInt("release_year"));
        f.setDeskripsi(rs.getString("description"));
        f.setPosterUrl(rs.getString("poster_url"));
        return f;
    }
}
