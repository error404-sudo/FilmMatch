package com.oop.web.webrekomendasifilmeditedv1.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    // Menyimpan koneksi supaya tidak membuat koneksi baru berulang kali.
    private static Connection conn;

    // Mengambil koneksi ke database. 
    // Jika koneksi belum ada atau sudah tertutup, maka dibuat koneksi baru.
    public static Connection getKoneksi() throws SQLException {
        if (conn == null || conn.isClosed()) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");  // Memuat driver MySQL
                String url  = "jdbc:mysql://localhost:3306/dbfilm_app?useSSL=false&serverTimezone=UTC";
                String user = "root";
                String pass = "";
                conn = DriverManager.getConnection(url, user, pass);  // Membuat koneksi baru
            } catch (ClassNotFoundException e) {
                throw new SQLException("Driver MySQL tidak ditemukan.", e);
            }
        }
        return conn;  // Mengembalikan koneksi untuk dipakai class lain
    }

    // Menutup koneksi database jika sudah tidak digunakan.
    public static void tutupKoneksi() {
        if (conn != null) {
            try { conn.close(); } catch (SQLException ignored) {}
        }
    }
}
