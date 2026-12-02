<?php
require __DIR__ . '/koneksi.php';

jalankan(function (PDO $db): void {
    $pengguna = akun($db);
    $sql = 'SELECT p.id, p.kategori_id, k.nama AS kategori, p.nama, p.deskripsi,
                   p.harga, p.stok, p.aktif, p.foto_ref
            FROM produk p JOIN kategori k ON k.id = p.kategori_id';
    if ($pengguna['peran'] === 'pelanggan') {
        $sql .= ' WHERE p.aktif = 1';
    }
    $produk = $db->query($sql . ' ORDER BY p.nama, p.id')->fetchAll();
    $kategori = $db->query('SELECT id, nama FROM kategori ORDER BY nama')->fetchAll();
    $faq = $db->query('SELECT id, pertanyaan, jawaban FROM faq ORDER BY id')->fetchAll();
    jawab(true, '', ['produk' => $produk, 'kategori' => $kategori, 'faq' => $faq]);
});
