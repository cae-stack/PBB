<?php
require __DIR__ . '/koneksi.php';

jalankan(function (PDO $db): void {
    $pengguna = akun($db);
    $aksi = isian('aksi');

    if ($aksi === 'lihat') {
        $sql = "SELECT o.id, o.nama_produk, o.harga_satuan, o.jumlah, o.total, o.status, p.nama AS pelanggan,
                       DATE_FORMAT(DATE_ADD(o.dibuat_pada, INTERVAL 7 HOUR), '%d/%m/%Y %H:%i') AS dibuat,
                       DATE_FORMAT(DATE_ADD(o.batas_pengambilan, INTERVAL 7 HOUR), '%d/%m/%Y %H:%i') AS batas,
                       (o.batas_pengambilan <= UTC_TIMESTAMP()) AS lewat_batas
                FROM pesanan o JOIN pengguna p ON o.pengguna_id = p.id";
        if ($pengguna['peran'] === 'pelanggan') {
            $sql .= ' WHERE o.pengguna_id = ?';
        }
        $query = $db->prepare($sql . ' ORDER BY o.id DESC');
        $query->execute($pengguna['peran'] === 'pelanggan' ? [$pengguna['id']] : []);
        jawab(true, '', ['pesanan' => $query->fetchAll()]);
    }

    if ($aksi === 'status' && $pengguna['peran'] === 'admin') {
        $id = angka('id', 1, 2147483647);
        $status = isian('status');
        if (!in_array($status, ['selesai', 'tidak_diambil'], true)) {
            jawab(false, 'Status tidak valid.');
        }
        $sql = "UPDATE pesanan SET status = ? WHERE id = ? AND status = 'siap_diambil'";
        if ($status === 'tidak_diambil') {
            $sql .= ' AND batas_pengambilan <= UTC_TIMESTAMP()';
        }
        $query = $db->prepare($sql);
        $query->execute([$status, $id]);
        if ($query->rowCount() !== 1) {
            jawab(false, 'Status sudah berubah atau batas pengambilan belum lewat.');
        }
        jawab(true, 'Status diperbarui.');
    }

    if ($aksi === 'hapus' && $pengguna['peran'] === 'admin') {
        $id = angka('id', 1, 2147483647);
        $query = $db->prepare("DELETE FROM pesanan WHERE id = ? AND status = 'tidak_diambil'");
        $query->execute([$id]);
        if ($query->rowCount() !== 1) {
            jawab(false, 'Pesanan sudah dihapus atau statusnya bukan Tidak Diambil.');
        }
        jawab(true, 'Pesanan dihapus.');
    }

    if ($aksi !== 'buat' || $pengguna['peran'] !== 'pelanggan') {
        jawab(false, 'Akun ini tidak memiliki akses untuk aksi tersebut.', [], 403);
    }

    $id = angka('id', 1, 2147483647);
    $jumlah = angka('jumlah', 1, 1000000);
    $referensi = isian('referensi');
    if (!preg_match('/\A[a-f0-9]{8}(?:-[a-f0-9]{4}){3}-[a-f0-9]{12}\z/', $referensi)) {
        jawab(false, 'Referensi pesanan tidak valid.');
    }

    try {
        $db->beginTransaction();
        $produk = $db->prepare('SELECT nama, harga, stok, aktif FROM produk WHERE id = ? FOR UPDATE');
        $produk->execute([$id]);
        $data = $produk->fetch();

        $query = $db->prepare('SELECT produk_id, jumlah FROM pesanan WHERE pengguna_id = ? AND referensi = ?');
        $query->execute([$pengguna['id'], $referensi]);
        $lama = $query->fetch();
        if ($lama) {
            $db->commit();
            if ((int) $lama['produk_id'] !== $id || (int) $lama['jumlah'] !== $jumlah) {
                jawab(false, 'Referensi sudah dipakai pada pesanan lain.');
            }
            jawab(true, 'Pesanan sudah tercatat. Lihat di Pesanan Saya.');
        }

        if (!$data || !$data['aktif'] || $jumlah > $data['stok']) {
            $db->rollBack();
            $sisa = $data && $data['aktif'] ? (int) $data['stok'] : 0;
            jawab(false, 'Stok tidak cukup. Stok tersedia: ' . $sisa . '.');
        }

        $db->prepare('UPDATE produk SET stok = stok - ? WHERE id = ?')->execute([$jumlah, $id]);
        $query = $db->prepare(
            'INSERT INTO pesanan (pengguna_id, produk_id, referensi, nama_produk, harga_satuan, jumlah, total,
                                  dibuat_pada, batas_pengambilan)
             VALUES (?, ?, ?, ?, ?, ?, ?, UTC_TIMESTAMP(), DATE_ADD(UTC_TIMESTAMP(), INTERVAL 2 HOUR))'
        );
        $query->execute([
            $pengguna['id'], $id, $referensi, $data['nama'], $data['harga'], $jumlah, $data['harga'] * $jumlah
        ]);
        $db->commit();
        jawab(true, 'Pesanan dibuat. Ambil dan bayar di toko dalam 2 jam.');
    } catch (PDOException $error) {
        if ($db->inTransaction()) {
            $db->rollBack();
        }
        throw $error;
    }
});
