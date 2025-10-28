package com.example.footballquiz;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

/**
 * 🏁 ResultActivity – Màn hình kết quả của trò chơi Football Quiz
 *
 * Nhiệm vụ:
 *   - Hiển thị điểm số của người chơi sau khi hoàn thành bài thi.
 *   - Lưu điểm vào cơ sở dữ liệu SQLite (thông qua DBHelper).
 *   - Hiển thị bảng xếp hạng Top 5 người chơi có điểm cao nhất.
 *   - Cho phép người chơi chọn “Chơi lại” hoặc “Thoát”.
 */
public class ResultActivity extends AppCompatActivity {

    // ======================= KHAI BÁO THÀNH PHẦN GIAO DIỆN =======================
    private TextView tvSummary;     // Hiển thị lời chúc và điểm số
    private TextView tvTopScores;   // Hiển thị danh sách top người chơi
    private Button btnReplay;       // Nút “Chơi lại”
    private Button btnExit;         // Nút “Thoát ứng dụng”
    private DBHelper dbHelper;      // Đối tượng hỗ trợ truy xuất cơ sở dữ liệu

    // ======================= PHƯƠNG THỨC KHỞI TẠO MÀN HÌNH =======================
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        // 🔗 Ánh xạ các View từ file XML
        tvSummary = findViewById(R.id.tvSummary);
        tvTopScores = findViewById(R.id.tvTopScores);
        btnReplay = findViewById(R.id.btnReplay);
        btnExit = findViewById(R.id.btnExit);

        // 🧠 Khởi tạo đối tượng DBHelper để lưu & đọc dữ liệu từ SQLite
        dbHelper = new DBHelper(this);

        // 📥 Nhận dữ liệu được truyền từ QuizActivity qua Intent
        String playerName = getIntent().getStringExtra("playerName");
        int score = getIntent().getIntExtra("score", 0);
        int total = getIntent().getIntExtra("total", 10);

        // 💾 Lưu điểm của người chơi vào cơ sở dữ liệu
        dbHelper.saveScore(playerName, score);

        // 🎉 Hiển thị lời chúc và điểm số
        tvSummary.setText("🎉 Chúc mừng " + playerName + "!\nBạn đạt: " + score + "/" + total + " điểm");

        // 🏆 Lấy danh sách top người chơi từ database
        ArrayList<String> topScores = dbHelper.getTopScores();
        StringBuilder sb = new StringBuilder("🏆 Top người chơi:\n");
        for (String s : topScores) {
            sb.append("• ").append(s).append("\n");
        }

        // 📊 Hiển thị danh sách top người chơi
        tvTopScores.setText(sb.toString());

        // 🔁 Khi nhấn “Chơi lại” → quay về màn hình chính
        btnReplay.setOnClickListener(v -> {
            Intent i = new Intent(ResultActivity.this, MainActivity.class);
            startActivity(i);
            finish(); // Kết thúc ResultActivity
        });

        // 🚪 Khi nhấn “Thoát” → thoát hoàn toàn ứng dụng
        btnExit.setOnClickListener(v -> finishAffinity());
    }
}
