<?php
declare(strict_types=1);

require_once __DIR__ . '/sesi.php';

function koneksi(): PDO
{
    return new PDO(
        'mysql:host=localhost;dbname=ayu_cake_ppb;charset=utf8mb4',
        'root',
        '',
        [
            PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION,
            PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
            PDO::ATTR_EMULATE_PREPARES => false
        ]
    );
}

function jawab(bool $berhasil, string $pesan = '', array $data = [], int $http = 200): void
{
    http_response_code($http);
    header('Content-Type: application/json; charset=utf-8');
    echo json_encode(['berhasil' => $berhasil, 'pesan' => $pesan] + $data, JSON_UNESCAPED_UNICODE);
    exit;
}

function jalankan(callable $aksi): void
{
    if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
        jawab(false, 'Gunakan metode POST.', [], 405);
    }

    try {
        $aksi(koneksi());
    } catch (PDOException $error) {
        error_log($error->getMessage());
        jawab(false, 'Terjadi kesalahan pada database.', [], 500);
    } catch (RuntimeException $error) {
        error_log($error->getMessage());
        jawab(false, 'Sesi tidak dapat diproses. Coba lagi.', [], 500);
    }
}

function isian(string $nama): string
{
    $nilai = $_POST[$nama] ?? '';
    return is_string($nilai) ? $nilai : '';
}

function angka(string $nama, int $min, int $maks): int
{
    $nilai = filter_var(isian($nama), FILTER_VALIDATE_INT, ['options' => [
        'min_range' => $min, 'max_range' => $maks
    ]]);
    if ($nilai === false) {
        jawab(false, 'Isian ' . str_replace('_', ' ', $nama) . ' tidak valid.');
    }
    return $nilai;
}

function idSesiPermintaan(): string
{
    $token = $_SERVER['HTTP_X_SESI_AYU'] ?? '';
    if (!preg_match('/\\ABearer ([a-f0-9]{64})\\z/', $token, $bagian)) {
        jawab(false, 'Silakan masuk kembali.', [], 401);
    }
    return hash('sha256', $bagian[1]);
}

function akun(PDO $db, ?string $peran = null): array
{
    $idSesi = idSesiPermintaan();
    $sesi = bacaSesiAyu($idSesi);
    if (!$sesi || !in_array($sesi['peran'] ?? '', ['admin', 'pelanggan'], true)) {
        jawab(false, 'Sesi berakhir. Silakan masuk kembali.', [], 401);
    }

    $tabel = $sesi['peran'] === 'admin' ? 'admin' : 'pengguna';
    $query = $db->prepare('SELECT id, kata_sandi_hash FROM ' . $tabel . ' WHERE id = ?');
    $query->execute([$sesi['akun_id']]);
    $pengguna = $query->fetch();
    if (!$pengguna || !hash_equals($sesi['sandi_ref'], hash('sha256', $pengguna['kata_sandi_hash']))) {
        hapusSesiAyu($idSesi);
        jawab(false, 'Sesi berakhir. Silakan masuk kembali.', [], 401);
    }
    if ($peran !== null && $sesi['peran'] !== $peran) {
        jawab(false, 'Akun ini tidak memiliki akses.', [], 403);
    }
    return ['id' => $pengguna['id'], 'peran' => $sesi['peran']];
}
