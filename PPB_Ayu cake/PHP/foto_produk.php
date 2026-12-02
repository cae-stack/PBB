<?php
require __DIR__ . '/koneksi.php';

if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    header('Allow: GET');
    http_response_code(405);
    exit;
}

$id = filter_var($_GET['id'] ?? '', FILTER_VALIDATE_INT, [
    'options' => ['min_range' => 1, 'max_range' => 2147483647]
]);
$ref = $_GET['ref'] ?? '';
if ($id === false || !is_string($ref) || !preg_match('/\A[a-f0-9]{64}\z/', $ref)) {
    http_response_code(404);
    exit;
}

try {
    $db = koneksi();
    $query = $db->prepare('SELECT foto, foto_mime FROM produk WHERE id = ? AND foto_ref = ?');
    $query->execute([$id, $ref]);
    $gambar = $query->fetch();
    if (!$gambar || !$gambar['foto']) {
        http_response_code(404);
        exit;
    }

    header('Content-Type: ' . $gambar['foto_mime']);
    header('X-Content-Type-Options: nosniff');
    header('Cache-Control: private, max-age=86400, immutable');
    header('Content-Length: ' . strlen($gambar['foto']));
    echo $gambar['foto'];
} catch (PDOException $error) {
    error_log($error->getMessage());
    http_response_code(500);
}

