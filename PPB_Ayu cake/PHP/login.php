<?php
require __DIR__ . '/koneksi.php';

jalankan(function (PDO $db): void {
    $identitas = trim(isian('username'));
    $sandi = isian('kata_sandi');
    if ($identitas === '' || trim($sandi) === '') {
        jawab(false, 'Isi Gmail atau username dan kata sandi.');
    }

    $query = $db->prepare(
        "SELECT id, nama, kata_sandi_hash, 'pelanggan' AS peran FROM pengguna WHERE gmail = ? OR username = ?
         UNION ALL
         SELECT id, nama, kata_sandi_hash, 'admin' AS peran FROM admin WHERE username = ?"
    );
    $query->execute([strtolower($identitas), $identitas, $identitas]);
    $hasil = $query->fetchAll();
    if (count($hasil) !== 1 || !password_verify($sandi, $hasil[0]['kata_sandi_hash'])) {
        jawab(false, 'Gmail, username, atau kata sandi salah.');
    }

    $pengguna = $hasil[0];
    $token = bin2hex(random_bytes(32));
    simpanSesiAyu(
        hash('sha256', $token),
        (int) $pengguna['id'],
        $pengguna['peran'],
        $pengguna['kata_sandi_hash'],
        time() + DURASI_SESI_AYU
    );
    jawab(true, 'Login berhasil.', [
        'nama' => $pengguna['nama'], 'peran' => $pengguna['peran'], 'token' => $token
    ]);
});
