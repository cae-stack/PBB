<?php
require __DIR__ . '/koneksi.php';

jalankan(function (PDO $db): void {
    akun($db, 'admin');
    $aksi = isian('aksi');
    $id = angka('id', 0, 2147483647);

    if ($aksi === 'simpan') {
        $pertanyaan = trim(isian('pertanyaan'));
        $jawaban = trim(isian('jawaban'));
        if (!preg_match('/\A.{1,150}\z/u', $pertanyaan)) {
            jawab(false, 'Isi pertanyaan, maksimal 150 karakter.');
        }
        if (!preg_match('/\A.{1,500}\z/su', $jawaban)) {
            jawab(false, 'Isi jawaban, maksimal 500 karakter.');
        }

        if ($id === 0) {
            $db->prepare('INSERT INTO faq (pertanyaan, jawaban) VALUES (?, ?)')
                ->execute([$pertanyaan, $jawaban]);
        } else {
            $query = $db->prepare('UPDATE faq SET pertanyaan = ?, jawaban = ? WHERE id = ?');
            $query->execute([$pertanyaan, $jawaban, $id]);
            if ($query->rowCount() === 0) {
                $cek = $db->prepare('SELECT 1 FROM faq WHERE id = ?');
                $cek->execute([$id]);
                if (!$cek->fetchColumn()) {
                    jawab(false, 'FAQ sudah tidak tersedia.');
                }
            }
        }
        jawab(true, 'FAQ disimpan.');
    }

    if ($aksi === 'hapus' && $id > 0) {
        $query = $db->prepare('DELETE FROM faq WHERE id = ?');
        $query->execute([$id]);
        if ($query->rowCount() === 0) {
            jawab(false, 'FAQ sudah tidak tersedia.');
        }
        jawab(true, 'FAQ dihapus.');
    }

    jawab(false, 'Aksi FAQ tidak valid.');
});
