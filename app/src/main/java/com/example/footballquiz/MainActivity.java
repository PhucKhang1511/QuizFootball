package com.example.footballquiz;

import android.content.Intent;
import android.os.Bundle;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * 🎮 MainActivity – Màn hình chính khi mở ứng dụng Football Quiz
 * Nhiệm vụ:
 *   - Cho người chơi nhập tên
 *   - Kiểm tra tên có hợp lệ hay chưa
 *   - Chuyển sang màn hình chọn chủ đề (CategoryActivity)
 */
public class MainActivity extends AppCompatActivity {

    // 🧩 Khai báo các thành phần giao diện
    private EditText etName;           // Ô nhập tên người chơi
    private Button btnConfirmName;     // Nút xác nhận để tiếp tục
    private Animation fadeIn;          // Hiệu ứng xuất hiện

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main); // Liên kết với layout activity_main.xml

        // =========================
        // 🔗 ÁNH XẠ VIEW TỪ LAYOUT
        // =========================
        etName = findViewById(R.id.etName);
        btnConfirmName = findViewById(R.id.btnConfirmName);

        // =========================
        // ✨ ÁP DỤNG HIỆU ỨNG CHO NÚT
        // =========================
        // Tải hiệu ứng fade_in từ thư mục res/anim
        fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in);
        // Gán hiệu ứng cho nút "Xác nhận tên"
        btnConfirmName.startAnimation(fadeIn);

        // =========================
        // 🧠 XỬ LÝ SỰ KIỆN KHI NHẤN NÚT
        // =========================
        btnConfirmName.setOnClickListener(v -> {
            // Lấy tên người chơi từ ô nhập
            String name = etName.getText().toString().trim();

            // Nếu người chơi chưa nhập tên → cảnh báo
            if (name.isEmpty()) {
                Toast.makeText(this, "⚠️ Vui lòng nhập tên!", Toast.LENGTH_SHORT).show();
                return;
            }

            // Nếu có tên → tạo Intent để chuyển sang CategoryActivity
            Intent intent = new Intent(MainActivity.this, CategoryActivity.class);

            // Gửi tên người chơi sang màn hình tiếp theo
            intent.putExtra("playerName", name);

            // Chạy Activity mới + hiệu ứng chuyển cảnh
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });
    }
}
