<?php
require_once 'db_config.php';

$action = $_GET['action'] ?? '';
$response = array();

switch ($action) {
    case 'list':
        $sql = "SELECT * FROM orders ORDER BY id DESC";
        $result = mysqli_query($conn, $sql);
        $orders = array();
        while ($row = mysqli_fetch_assoc($result)) {
            $row['total_price'] = (float)$row['total_price'];
            $row['weight'] = (float)$row['weight'];
            $row['is_paid'] = $row['is_paid'] == 1;
            $orders[] = $row;
        }
        $response['success'] = true;
        $response['data'] = $orders;
        break;

    case 'add':
        $name = $_POST['customer_name'] ?? '';
        $phone = $_POST['phone_number'] ?? '';
        $weight = $_POST['weight'] ?? 0;
        $total = $_POST['total_price'] ?? 0;
        $status = $_POST['status'] ?? 'Diterima';
        $entry = $_POST['entry_date'] ?? '';
        $est = $_POST['estimated_date'] ?? '';

        $sql = "INSERT INTO orders (customer_name, phone_number, weight, total_price, status, entry_date, estimated_date)
                VALUES ('$name', '$phone', '$weight', '$total', '$status', '$entry', '$est')";

        if (mysqli_query($conn, $sql)) {
            $response['success'] = true;
            $response['message'] = "Order added";
        } else {
            $response['success'] = false;
            $response['message'] = "Failed to add order";
        }
        break;

    case 'update':
        $id = $_POST['id'] ?? 0;
        $name = $_POST['customer_name'] ?? '';
        $phone = $_POST['phone_number'] ?? '';
        $weight = $_POST['weight'] ?? 0;
        $total = $_POST['total_price'] ?? 0;
        $status = $_POST['status'] ?? '';
        $paid = isset($_POST['is_paid']) ? ($_POST['is_paid'] == 'true' ? 1 : 0) : null;

        $updateFields = array();
        if ($name) $updateFields[] = "customer_name = '$name'";
        if ($phone) $updateFields[] = "phone_number = '$phone'";
        if ($weight) $updateFields[] = "weight = '$weight'";
        if ($total) $updateFields[] = "total_price = '$total'";
        if ($status) $updateFields[] = "status = '$status'";
        if ($paid !== null) $updateFields[] = "is_paid = $paid";

        if (empty($updateFields)) {
            $response['success'] = false;
            $response['message'] = "Nothing to update";
        } else {
            $sql = "UPDATE orders SET " . implode(", ", $updateFields) . " WHERE id = $id";
            if (mysqli_query($conn, $sql)) {
                $response['success'] = true;
                $response['message'] = "Order updated";
            } else {
                $response['success'] = false;
                $response['message'] = "Update failed";
            }
        }
        break;

    case 'delete':
        $id = $_POST['id'] ?? 0;
        $sql = "DELETE FROM orders WHERE id = $id";
        if (mysqli_query($conn, $sql)) {
            $response['success'] = true;
            $response['message'] = "Order deleted";
        } else {
            $response['success'] = false;
            $response['message'] = "Delete failed";
        }
        break;

    default:
        $response['success'] = false;
        $response['message'] = "Invalid action";
        break;
}

echo json_encode($response);
mysqli_close($conn);
?>
