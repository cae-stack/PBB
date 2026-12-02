<?php
require __DIR__ . '/koneksi.php';

jalankan(function (PDO $db): void {
    akun($db, 'admin');
    $aksi = isian('aksi');
    $id = angka('id', 0, 2147483647);

    if ($aksi === 'hapus' && $id > 0) {
        try {
            $query = $db->prepare('DELETE FROM produk WHERE id = ?');
            $query->execute([$id]);
            jawab(true, 'Produk dihapus.');
        } catch (PDOException $error) {
            if ((int) ($error->errorInfo[1] ?? 0) === 1451) {
                jawab(false, 'Produk memiliki riwayat pesanan. Nonaktifkan melalui Edit Produk.');
            }
            throw $error;
        }
    }
    if ($aksi !== 'simpan') {
        jawab(false, 'Aksi produk tidak valid.');
    }

    $nama = trim(isian('nama'));
    if (!preg_match('/\A.{1,100}\z/u', $nama)) {
        jawab(false, 'Isi nama produk, maksimal 100 karakter.');
    }
    $deskripsi = $_POST['deskripsi'] ?? null;
    if ($deskripsi !== null) {
        if (!is_string($deskripsi) || !preg_match('/\A.{0,300}\z/su', trim($deskripsi))) {
            jawab(false, 'Deskripsi produk maksimal 300 karakter.');
        }
        $deskripsi = trim($deskripsi);
    }
    $kategori = angka('kategori_id', 1, 2147483647);
    $harga = angka('harga', 1, 1000000000);
    $aktif = angka('aktif', 0, 1);
    $stok = angka('stok', $id === 0 ? 0 : -1000000, 1000000);
    $foto = null;
    $fotoMime = null;
    $fotoRef = null;
    $unggahan = $_FILES['foto'] ?? null;
    if ($unggahan && $unggahan['error'] !== UPLOAD_ERR_NO_FILE) {
        if ($unggahan['error'] !== UPLOAD_ERR_OK || $unggahan['size'] > 2 * 1024 * 1024
            || !is_uploaded_file($unggahan['tmp_name'])) {
            jawab(false, 'Foto gagal diunggah. Ukuran maksimal 2 MB.');
        }

        $info = @getimagesize($unggahan['tmp_name']);
        if (!$info || !in_array($info['mime'], ['image/jpeg', 'image/png', 'image/webp'], true)
            || $info[0] > 4096 || $info[1] > 4096) {
            jawab(false, 'Gunakan foto JPG, PNG, atau WebP dengan ukuran gambar maksimal 4096 piksel.');
        }

        $foto = file_get_contents($unggahan['tmp_name']);
        if ($foto === false || $foto === '') {
            jawab(false, 'Foto tidak dapat dibaca.');
        }
        $fotoMime = $info['mime'];
        $fotoRef = hash('sha256', $foto);
    }

    try {
        if ($id === 0) {
            $db->prepare('INSERT INTO produk (kategori_id, nama, deskripsi, harga, stok, aktif, foto, foto_mime, foto_ref)
                 VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)')
                ->execute([$kategori, $nama, $deskripsi ?? '', $harga, $stok, $aktif, $foto, $fotoMime, $fotoRef]);
        } else {
            $db->beginTransaction();
            $query = $db->prepare('SELECT stok FROM produk WHERE id = ? FOR UPDATE');
            $query->execute([$id]);
            $stokAwal = $query->fetchColumn();
            if ($stokAwal === false || $stokAwal + $stok < 0 || $stokAwal + $stok > 1000000) {
                $db->rollBack();
                jawab(false, 'Produk tidak ditemukan atau penyesuaian stok di luar batas.');
            }
            $db->prepare('UPDATE produk SET kategori_id = ?, nama = ?, deskripsi = COALESCE(?, deskripsi),
                            harga = ?, stok = ?, aktif = ?,
                            foto = COALESCE(?, foto), foto_mime = COALESCE(?, foto_mime),
                            foto_ref = COALESCE(?, foto_ref) WHERE id = ?')
                ->execute([$kategori, $nama, $deskripsi, $harga, $stokAwal + $stok, $aktif, $foto, $fotoMime, $fotoRef, $id]);
            $db->commit();
        }
    } catch (PDOException $error) {
        if ($db->inTransaction()) {
            $db->rollBack();
        }
        if ((int) ($error->errorInfo[1] ?? 0) === 1452) {
            jawab(false, 'Kategori sudah tidak tersedia.');
        }
        throw $error;
    }

    jawab(true, 'Produk disimpan.');
});
