<?php
/**
 * REST API PHP -> Supabase (PostgREST via cURL)
 * Taruh folder ini di C:\xampp\htdocs\studio_api\
 * Uji di browser: http://localhost/studio_api/bookings
 */
require __DIR__ . '/config.php';

header('Content-Type: application/json; charset=utf-8');
header('Access-Control-Allow-Origin: *');
header('Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS');
header('Access-Control-Allow-Headers: Content-Type');

function kirim(int $kode, $data = null) {
    http_response_code($kode);
    if ($data !== null) echo json_encode($data, JSON_UNESCAPED_UNICODE);
    exit;
}

function supabase(string $method, string $query = '', ?array $body = null): array {
    $headers = ['apikey: ' . SUPABASE_KEY, 'Content-Type: application/json', 'Prefer: return=representation'];
    if (str_starts_with(SUPABASE_KEY, 'eyJ')) $headers[] = 'Authorization: Bearer ' . SUPABASE_KEY;

    $ch = curl_init(SUPABASE_URL . '/rest/v1/booking' . $query);
    curl_setopt_array($ch, [
        CURLOPT_CUSTOMREQUEST  => $method,
        CURLOPT_RETURNTRANSFER => true,
        CURLOPT_HTTPHEADER     => $headers,
        CURLOPT_TIMEOUT        => 10,
        CURLOPT_SSL_VERIFYPEER => VERIFY_SSL,
    ]);
    if ($body !== null) curl_setopt($ch, CURLOPT_POSTFIELDS, json_encode($body));

    $res = curl_exec($ch);
    if ($res === false) kirim(502, ['error' => 'Tidak bisa menghubungi Supabase: ' . curl_error($ch)]);
    $kode = curl_getinfo($ch, CURLINFO_HTTP_CODE);
    curl_close($ch);

    $data = json_decode($res, true);
    if ($kode >= 400) kirim(502, ['error' => 'Supabase menolak permintaan', 'detail' => $data]);
    return [$kode, $data ?? []];
}

function ambilInput(bool $lengkap): array {
    $in = json_decode(file_get_contents('php://input'), true) ?? [];
    $data = [];
    foreach (['nama_pelanggan', 'paket', 'tanggal', 'jam', 'status', 'catatan'] as $k) {
        if (array_key_exists($k, $in)) $data[$k] = is_string($in[$k]) ? trim($in[$k]) : $in[$k];
    }
    if ($lengkap) {
        foreach (['nama_pelanggan', 'paket', 'tanggal', 'jam'] as $k) {
            if (($data[$k] ?? '') === '') kirim(400, ['error' => "$k wajib diisi"]);
        }
    }
    if (isset($data['tanggal'])) {
        $p = explode('-', $data['tanggal']);
        if (count($p) !== 3 || !checkdate((int)$p[1], (int)$p[2], (int)$p[0])) {
            kirim(422, ['error' => 'tanggal harus berformat yyyy-MM-dd']);
        }
    }
    if (isset($data['status']) && !in_array($data['status'], ['menunggu', 'selesai'], true)) {
        kirim(422, ['error' => 'status harus menunggu atau selesai']);
    }
    return $data;
}

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') kirim(204);

$method  = $_SERVER['REQUEST_METHOD'];
$uriPath = parse_url($_SERVER['REQUEST_URI'], PHP_URL_PATH);
$dir     = rtrim(dirname($_SERVER['SCRIPT_NAME']), '/\\');
if ($dir !== '' && str_starts_with($uriPath, $dir)) $uriPath = substr($uriPath, strlen($dir));
$parts = array_values(array_filter(explode('/', trim($uriPath, '/'))));

// /bookings
if (count($parts) === 1 && $parts[0] === 'bookings') {
    if ($method === 'GET') {
        $q = '?select=*&order=id.desc';
        if (isset($_GET['status']) && in_array($_GET['status'], ['menunggu', 'selesai'], true)) {
            $q .= '&status=eq.' . $_GET['status'];
        }
        if (isset($_GET['_limit']) && ctype_digit($_GET['_limit'])) {
            $q .= '&limit=' . max(1, (int)$_GET['_limit']);
        }
        [, $rows] = supabase('GET', $q);
        kirim(200, $rows);
    }
    if ($method === 'POST') {
        [, $rows] = supabase('POST', '', ambilInput(true));
        kirim(201, $rows[0] ?? null);
    }
}

// /bookings/{id}
if (count($parts) === 2 && $parts[0] === 'bookings' && ctype_digit($parts[1])) {
    $id = (int)$parts[1];
    if ($method === 'GET') {
        [, $rows] = supabase('GET', "?select=*&id=eq.$id");
        if (!$rows) kirim(404, ['error' => 'Booking tidak ditemukan']);
        kirim(200, $rows[0]);
    }
    if ($method === 'PUT') {
        $data = ambilInput(false);
        if (!$data) kirim(400, ['error' => 'Tidak ada data untuk diubah']);
        [, $rows] = supabase('PATCH', "?id=eq.$id", $data);
        if (!$rows) kirim(404, ['error' => 'Booking tidak ditemukan']);
        kirim(200, $rows[0]);
    }
    if ($method === 'DELETE') {
        [, $rows] = supabase('DELETE', "?id=eq.$id");
        if (!$rows) kirim(404, ['error' => 'Booking tidak ditemukan']);
        kirim(204);
    }
}

kirim(404, ['error' => 'Endpoint tidak ditemukan']);
