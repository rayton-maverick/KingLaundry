<?php
require_once 'db_config.php';

$username = $_POST['username'] ?? '';
$password = $_POST['password'] ?? '';

$response = array();

if (empty($username) || empty($password)) {
    $response['success'] = false;
    $response['message'] = "Username and password required";
} else {
    $sql = "SELECT * FROM users WHERE username = '$username' AND password = '$password'";
    $result = mysqli_query($conn, $sql);

    if (mysqli_num_rows($result) > 0) {
        $user = mysqli_fetch_assoc($result);
        $response['success'] = true;
        $response['message'] = "Login successful";
        $response['user'] = array(
            'id' => $user['id'],
            'username' => $user['username'],
            'full_name' => $user['full_name']
        );
    } else {
        $response['success'] = false;
        $response['message'] = "Invalid username or password";
    }
}

echo json_encode($response);
mysqli_close($conn);
?>
