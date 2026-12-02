<?php
require __DIR__ . '/koneksi.php';

jalankan(function (PDO $db): void {
    akun($db);
    hapusSesiAyu(idSesiPermintaan());
    jawab(true, 'Sesi berakhir.');
});

