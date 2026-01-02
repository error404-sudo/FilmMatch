package com.oop.web.webrekomendasifilmeditedv1.model;
/*
   Interface ini digunakan sebagai penanda bahwa suatu kelas memiliki identitas unik.
   Setiap kelas yang mengimplementasikannya wajib menyediakan method untuk mengambil ID.
*/
public interface Identifiable {
    long getId();
}
