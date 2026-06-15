<?php
require_once 'db_config.php';

$username = $_POST['username'] ?? '';
$password = $_POST['password'] ?? '';
$full_name = $_POST['full_name'] ?? '';

$response = array();

if (empty($username) || empty($password) || empty($full_name)) {
    $response['success'] = false;
    $response['message'] = "Field cannot be empty";
} else {
    // Check if username exists
    $check = mysqli_query($conn, "SELECT * FROM users WHERE username = '$username'");
    if (mysqli_num_rows($check) > 0) {
        $response['success'] = false;
        $response['message'] = "Username already exists";
    } else {
        $sql = "INSERT INTO users (username, password, full_name) VALUES ('$username', '$password', '$full_name')";
        if (mysqli_query($conn, $sql)) {
            $response['success'] = true;
            $response['message'] = "Registration successful";
        } else {
            $response['success'] = false;
            $response['message'] = "Registration failed: " . mysqli_error($conn);
        }
    }
}

echo json_encode($response);
mysqli_close($conn);
?>
