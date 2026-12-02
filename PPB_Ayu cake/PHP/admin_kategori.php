<?php
require __DIR__ . '/koneksi.php';

jalankan(function (PDO $db): void {
    akun($db, 'admin');
    $aksi = isian('aksi');
    $id = angka('id', 0, 2147483647);
    $nama = trim(isian('nama'));

    if ($aksi === 'simpan') {
        if (!preg_match('/\A.{1,80}\z/u', $nama)) {
            jawab(false, 'Isi nama kategori, maksimal 80 karakter.');
        }
        try {
            if ($id === 0) {
                $db->prepare('INSERT INTO kategori (nama) VALUES (?)')->execute([$nama]);
            } else {
                $db->prepare('UPDATE kategori SET nama = ? WHERE id = ?')->execute([$nama, $id]);
            }
            jawab(true, 'Kategori disimpan.');
        } catch (PDOException $error) {
            if ((int) ($error->errorInfo[1] ?? 0) === 1062) {
                jawab(false, 'Nama kategori sudah digunakan.');
            }
            throw $error;
        }
    }
    if ($aksi === 'hapus' && $id > 0) {
        try {
            $db->prepare('DELETE FROM kategori WHERE id = ?')->execute([$id]);
            jawab(true, 'Kategori dihapus.');
        } catch (PDOException $error) {
            if ((int) ($error->errorInfo[1] ?? 0) === 1451) {
                jawab(false, 'Kategori masih dipakai produk.');
            }
            throw $error;
        }
    }

    jawab(false, 'Aksi kategori tidak valid.');
});
