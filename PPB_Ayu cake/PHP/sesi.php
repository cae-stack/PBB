<?php
declare(strict_types=1);

const DURASI_SESI_AYU = 43200;

function bukaSesiAyu(string $id, bool $buat = false): bool
{
    static $folder = null;
    if ($folder === null) {
        $dasar = (string) ini_get('session.save_path');
        if ($dasar === '' || strpos($dasar, ';') !== false) {
            $dasar = sys_get_temp_dir();
        }
        $folder = $dasar . DIRECTORY_SEPARATOR . 'ayu_cake_ppb_sessions';
        if (!is_dir($folder) && !@mkdir($folder, 0700, true) && !is_dir($folder)) {
            throw new RuntimeException('Direktori sesi Ayu Cake tidak dapat dibuat.');
        }
    }

    session_name('AYU_CAKE_PPB');
    session_id($id);
    if (!session_start([
        'save_handler' => 'files',
        'save_path' => $folder,
        'use_cookies' => 0,
        'use_only_cookies' => 1,
        'use_trans_sid' => 0,
        'use_strict_mode' => $buat ? 0 : 1,
        'gc_maxlifetime' => DURASI_SESI_AYU,
        'cache_limiter' => ''
    ])) {
        throw new RuntimeException('Sesi Ayu Cake tidak dapat dibuka.');
    }

    if (session_id() !== $id) {
        session_abort();
        return false;
    }
    return true;
}

function simpanSesiAyu(string $id, int $akunId, string $peran, string $hashSandi, int $kedaluwarsa): void
{
    if (!bukaSesiAyu($id, true)) {
        throw new RuntimeException('Identitas sesi Ayu Cake tidak cocok.');
    }
    $_SESSION = [
        'akun_id' => $akunId,
        'peran' => $peran,
        'sandi_ref' => hash('sha256', $hashSandi),
        'berlaku_sampai' => $kedaluwarsa
    ];
    if (!session_write_close()) {
        throw new RuntimeException('Sesi Ayu Cake tidak dapat disimpan.');
    }
}

function bacaSesiAyu(string $id): ?array
{
    if (!bukaSesiAyu($id)) {
        return null;
    }

    $sesi = $_SESSION;
    if (($sesi['berlaku_sampai'] ?? 0) <= time()) {
        session_destroy();
        return null;
    }

    session_abort();
    return $sesi;
}

function hapusSesiAyu(string $id): void
{
    if (bukaSesiAyu($id)) {
        $_SESSION = [];
        session_destroy();
    }
}

