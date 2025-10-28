package com.example.footballquiz;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat; // ✅ Dùng cho getColor() mới

public class CategoryActivity extends AppCompatActivity {

    // 🔹 Khai báo các biến giao diện
    private ListView lvCategories; // Danh sách hiển thị các chủ đề quiz
    private TextView tvWelcome;    // Dòng chào người chơi
    private String playerName;     // Tên người chơi được truyền từ MainActivity
    private Animation fadeIn;      // Hiệu ứng mờ dần khi xuất hiện giao diện

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category); // Gắn layout XML cho Activity này

        // 🔗 Ánh xạ các view từ layout
        lvCategories = findViewById(R.id.lvCategories);
        tvWelcome = findViewById(R.id.tvWelcome);

        // 🎯 Nhận tên người chơi từ Intent (nếu không có thì đặt mặc định)
        playerName = getIntent().getStringExtra("playerName");
        if (playerName == null || playerName.trim().isEmpty()) {
            playerName = "Người chơi";
        }

        // ✨ Tạo hiệu ứng fade-in (mờ dần xuất hiện)
        fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in);
        tvWelcome.startAnimation(fadeIn);

        // 👋 Hiển thị lời chào và hướng dẫn
        // 👉 Dùng getString() + placeholder để tránh cảnh báo hardcoded text
        String welcomeText = getString(R.string.welcome_message, playerName);
        tvWelcome.setText(welcomeText);

        // 📋 Danh sách hiển thị cho người dùng (emoji + tên)
        String[] displayCategories = {
                "🌍 World Cup",
                "👟 Cầu thủ",
                "🏟️ Câu lạc bộ",
                "🏆 Giải đấu",
                "🎯 Tất cả"
        };

        // 📦 Danh sách thực tế lưu trong database
        String[] dbCategories = {"World Cup", "Cầu thủ", "Câu lạc bộ", "Giải đấu", "Tất cả"};

        // 🧱 Tạo adapter hiển thị danh sách chủ đề
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                this, android.R.layout.simple_list_item_1, displayCategories) {

            // Tuỳ chỉnh hiển thị từng item trong danh sách
            @NonNull
            @Override
            public View getView(int position, View convertView, @NonNull android.view.ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                TextView textView = view.findViewById(android.R.id.text1);

                // ✅ Dùng ContextCompat.getColor() thay vì getColor() (đã deprecated)
                textView.setTextColor(ContextCompat.getColor(CategoryActivity.this, android.R.color.white));

                textView.setTextSize(20);
                textView.setPadding(20, 25, 20, 25);
                return view;
            }
        };

        // 🔧 Gắn adapter vào ListView
        lvCategories.setAdapter(adapter);
        lvCategories.startAnimation(fadeIn);

        // 🖱️ Xử lý sự kiện khi người chơi chọn 1 chủ đề
        lvCategories.setOnItemClickListener((parent, view, position, id) -> {
            String selectedCategory = dbCategories[position];

            // 🏁 Mở QuizActivity và truyền dữ liệu
            Intent intent = new Intent(CategoryActivity.this, QuizActivity.class);
            intent.putExtra("playerName", playerName);
            intent.putExtra("category", selectedCategory);

            startActivity(intent);

            // Hiệu ứng chuyển mượt mà
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });
    }
}
