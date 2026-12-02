<?php
require __DIR__ . '/koneksi.php';

jalankan(function (PDO $db): void {
    $nama = trim(isian('nama'));
    $gmail = strtolower(trim(isian('gmail')));
    $nomorHp = str_replace([' ', '-'], '', trim(isian('nomor_hp')));
    $sandi = isian('kata_sandi');
    $konfirmasi = isian('konfirmasi_kata_sandi');

    if (!preg_match('/\A.{1,100}\z/u', $nama)) {
        jawab(false, 'Isi nama dengan maksimal 100 karakter.');
    }
    if (strlen($gmail) > 254 || !filter_var($gmail, FILTER_VALIDATE_EMAIL) ||
        !preg_match('/\A[a-z0-9]+(?:[.][a-z0-9]+)*(?:[+][a-z0-9._-]+)?@gmail[.]com\z/', $gmail)) {
        jawab(false, 'Masukkan alamat Gmail yang valid.');
    }
    if (strpos($nomorHp, '08') === 0) {
        $nomorHp = '+62' . substr($nomorHp, 1);
    } elseif (strpos($nomorHp, '628') === 0) {
        $nomorHp = '+' . $nomorHp;
    }
    if (!preg_match('/\A[+]628[0-9]{8,11}\z/', $nomorHp)) {
        jawab(false, 'Masukkan nomor HP Indonesia yang valid.');
    }
    if (trim($sandi) === '' || !preg_match('/\A.{8,}\z/u', $sandi) ||
        strlen($sandi) > 72 || strpos($sandi, "\0") !== false) {
        jawab(false, 'Isi kata sandi minimal 8 karakter dan maksimal 72 byte.');
    }
    if ($konfirmasi !== $sandi) {
        jawab(false, 'Konfirmasi kata sandi tidak sama.');
    }

    try {
        $query = $db->prepare(
            'INSERT INTO pengguna (nama, gmail, nomor_hp, kata_sandi_hash) VALUES (?, ?, ?, ?)'
        );
        $query->execute([$nama, $gmail, $nomorHp, password_hash($sandi, PASSWORD_DEFAULT)]);
    } catch (PDOException $error) {
        if ((int) ($error->errorInfo[1] ?? 0) === 1062) {
            jawab(false, 'Gmail sudah digunakan.');
        }
        throw $error;
    }

    jawab(true, 'Pendaftaran berhasil. Silakan masuk.');
});
