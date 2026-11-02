package com.zirocraft.billingsoftware.exception;

/**
 * Kesalahan karena aturan bisnis (shift sudah ditutup, nota tidak ditemukan, dan sejenisnya).
 * Pesannya aman ditampilkan ke klien. Bug pemrograman JANGAN memakai kelas ini.
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}