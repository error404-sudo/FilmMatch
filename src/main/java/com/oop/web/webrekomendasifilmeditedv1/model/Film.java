package com.oop.web.webrekomendasifilmeditedv1.model;

/*
   Kelas ini digunakan untuk merepresentasikan satu data film dalam aplikasi.
   Setiap objek Film menggambarkan satu baris data dari tabel "movies" di database.
*/
public class Film implements Identifiable {

    private long id;
    private String judul;
    private String genre;
    private double rating;
    private int tahunRilis;
    private String deskripsi;
    private String posterUrl;
    
    public Film() {}
    public Film(long id, String judul, String genre, double rating,
                int tahunRilis, String deskripsi, String posterUrl) {

        this.id = id;
        this.judul = judul;
        this.genre = genre;
        this.rating = rating;
        this.tahunRilis = tahunRilis;
        this.deskripsi = deskripsi;
        this.posterUrl = posterUrl;
    }

    @Override
    public long getId() { 
        return id; 
    }
    public void setId(long id) { 
        this.id = id; 
    }
    public String getJudul() { 
        return judul; 
    }
    public void setJudul(String judul) { 
        this.judul = judul; 
    }
    public String getGenre() { 
        return genre; 
    }
    public void setGenre(String genre) { 
        this.genre = genre; 
    }
    public double getRating() { 
        return rating; 
    }
    public void setRating(double rating) { 
        this.rating = rating; 
    }
    public int getTahunRilis() { 
        return tahunRilis; 
    }
    public void setTahunRilis(int tahunRilis) { 
        this.tahunRilis = tahunRilis; 
    }
    public String getDeskripsi() { 
        return deskripsi; 
    }
    public void setDeskripsi(String deskripsi) { 
        this.deskripsi = deskripsi; 
    }
    public String getPosterUrl() { 
        return posterUrl; 
    }
    public void setPosterUrl(String posterUrl) { 
        this.posterUrl = posterUrl; 
    }
}
