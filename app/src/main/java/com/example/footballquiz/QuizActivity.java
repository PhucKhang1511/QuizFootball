package com.example.footballquiz;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

/**
 * 🎯 QuizActivity – Màn hình chính của trò chơi trắc nghiệm
 * Nhiệm vụ:
 *   - Hiển thị câu hỏi và các đáp án
 *   - Cho phép chọn, bỏ qua, đổi câu, hoặc dùng quyền trợ giúp
 *   - Tính điểm và chuyển sang màn hình kết quả
 */
public class QuizActivity extends AppCompatActivity {

    // ===================== KHAI BÁO THÀNH PHẦN UI =====================
    private TextView tvQuestion, tvTimer;       // Hiển thị câu hỏi và thời gian
    private RadioGroup rgOptions;               // Nhóm lựa chọn đáp án
    private RadioButton rbOption1, rbOption2, rbOption3, rbOption4;
    private Button btnNext, btnPrevious;        // Nút điều hướng
    private Button btn5050, btnHint, btnSkip, btnChange; // 4 quyền trợ giúp

    // ===================== BIẾN ĐIỀU KHIỂN =====================
    private ArrayList<Question> questionList;   // Danh sách câu hỏi
    private int currentQuestionIndex = 0;       // Câu hỏi hiện tại
    private int score = 0;                      // Điểm người chơi
    private CountDownTimer countDownTimer;      // Bộ đếm thời gian cho mỗi câu
    private static final long TIME_LIMIT = 15000; // 15 giây mỗi câu
    private long timeLeft = TIME_LIMIT;

    // ===================== THÔNG TIN NGƯỜI CHƠI =====================
    private String playerName;  // Tên người chơi nhận từ MainActivity
    private String category;    // Chủ đề câu hỏi nhận từ CategoryActivity

    // ===================== TRẠNG THÁI & ANIMATION =====================
    private boolean isAnswerChecked = false;
    private Animation fadeIn;   // Hiệu ứng xuất hiện mượt mà

    private int[] selectedAnswers;              // Mảng lưu đáp án đã chọn
    private boolean used5050 = false, usedHint = false, usedSkip = false, usedChange = false;

    // ================================================================
    // 🚀 onCreate() – Hàm khởi tạo Activity
    // ================================================================
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        // 🔹 Ánh xạ các thành phần từ XML
        tvQuestion = findViewById(R.id.tvQuestion);
        tvTimer = findViewById(R.id.tvTimer);
        rgOptions = findViewById(R.id.rgOptions);
        rbOption1 = findViewById(R.id.rbOption1);
        rbOption2 = findViewById(R.id.rbOption2);
        rbOption3 = findViewById(R.id.rbOption3);
        rbOption4 = findViewById(R.id.rbOption4);
        btnNext = findViewById(R.id.btnNext);
        btnPrevious = findViewById(R.id.btnPrevious);
        btn5050 = findViewById(R.id.btn5050);
        btnHint = findViewById(R.id.btnHint);
        btnSkip = findViewById(R.id.btnSkip);
        btnChange = findViewById(R.id.btnChange);

        fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in);

        // 🎮 Nhận dữ liệu từ Activity trước đó
        playerName = getIntent().getStringExtra("playerName");
        category = getIntent().getStringExtra("category");

        // 📚 Lấy danh sách câu hỏi theo chủ đề từ cơ sở dữ liệu
        DBHelper dbHelper = new DBHelper(this);
        questionList = dbHelper.getQuestionsByCategory(category, 10);
        selectedAnswers = new int[questionList.size()];

        // ⚠️ Nếu không có câu hỏi trong chủ đề
        if (questionList.isEmpty()) {
            tvQuestion.setText("❌ Không có câu hỏi nào trong chủ đề \"" + category + "\"!");
            btnNext.setEnabled(false);
            btnPrevious.setEnabled(false);
            return;
        }

        // Hiển thị câu hỏi đầu tiên
        showQuestion();

        // 🎯 Sự kiện Nút “Câu tiếp theo”
        btnNext.setOnClickListener(v -> {
            v.startAnimation(AnimationUtils.loadAnimation(this, R.anim.button_click));
            checkAnswer();
            if (currentQuestionIndex < questionList.size() - 1) {
                currentQuestionIndex++;
                showQuestion();
            } else {
                finishQuiz(); // Khi đã hết câu hỏi
            }
        });

        // ⬅️ Nút “Câu trước”
        btnPrevious.setOnClickListener(v -> {
            v.startAnimation(AnimationUtils.loadAnimation(this, R.anim.button_click));
            if (currentQuestionIndex > 0) {
                currentQuestionIndex--;
                showQuestion();
            }
        });

        // ===================== 4 NÚT TRỢ GIÚP =====================
        setupHelpButtons();
    }

    // ================================================================
    // 🧩 Hiển thị câu hỏi hiện tại
    // ================================================================
    private void showQuestion() {
        resetTimer();
        startTimer();
        isAnswerChecked = false;

        Question q = questionList.get(currentQuestionIndex);
        tvQuestion.startAnimation(fadeIn);

        // Hiển thị nội dung câu hỏi và đáp án
        tvQuestion.setText((currentQuestionIndex + 1) + ". " + q.getQuestion());
        rbOption1.setText(q.getOption1());
        rbOption2.setText(q.getOption2());
        rbOption3.setText(q.getOption3());
        rbOption4.setText(q.getOption4());
        rgOptions.clearCheck();

        // Kích hoạt lại các lựa chọn (phòng khi bị ẩn bởi 50/50)
        rbOption1.setEnabled(true);
        rbOption2.setEnabled(true);
        rbOption3.setEnabled(true);
        rbOption4.setEnabled(true);
        rbOption1.setAlpha(1f);
        rbOption2.setAlpha(1f);
        rbOption3.setAlpha(1f);
        rbOption4.setAlpha(1f);

        // Đổi text nút cuối thành “Hoàn thành”
        btnNext.setText(currentQuestionIndex == questionList.size() - 1
                ? "🎯 Hoàn thành"
                : "➡️ Câu tiếp theo");
    }

    // ================================================================
    // ✅ Kiểm tra đáp án người chơi chọn
    // ================================================================
    private void checkAnswer() {
        int selectedId = rgOptions.getCheckedRadioButtonId();
        if (selectedId == -1) return;

        int selectedAnswer = getAnswerNumber(selectedId);
        selectedAnswers[currentQuestionIndex] = selectedAnswer;

        if (selectedAnswer == questionList.get(currentQuestionIndex).getCorrectAnswer()) {
            score++; // Cộng điểm nếu đúng
        }
    }

    // Lấy số thứ tự đáp án dựa theo ID của RadioButton
    private int getAnswerNumber(int id) {
        if (id == R.id.rbOption1) return 1;
        else if (id == R.id.rbOption2) return 2;
        else if (id == R.id.rbOption3) return 3;
        else return 4;
    }

    // Lấy đối tượng RadioButton tương ứng với số
    private RadioButton getRadioButton(int number) {
        switch (number) {
            case 1: return rbOption1;
            case 2: return rbOption2;
            case 3: return rbOption3;
            default: return rbOption4;
        }
    }

    // ================================================================
    // 🧠 Thiết lập các quyền trợ giúp
    // ================================================================
    private void setupHelpButtons() {

        // 1️⃣ 50/50 – loại bỏ 2 đáp án sai
        btn5050.setOnClickListener(v -> {
            v.startAnimation(AnimationUtils.loadAnimation(this, R.anim.button_click));
            if (used5050) {
                Toast.makeText(this, "⚠️ Bạn đã dùng 50/50 rồi!", Toast.LENGTH_SHORT).show();
                return;
            }
            used5050 = true;
            apply5050();
        });

        // 2️⃣ Gợi ý – hé mở chữ cái đầu
        btnHint.setOnClickListener(v -> {
            v.startAnimation(AnimationUtils.loadAnimation(this, R.anim.button_click));
            if (usedHint) {
                Toast.makeText(this, "⚠️ Bạn đã dùng Gợi ý rồi!", Toast.LENGTH_SHORT).show();
                return;
            }
            usedHint = true;
            showHint();
        });

        // 3️⃣ Bỏ qua – sang câu kế tiếp
        btnSkip.setOnClickListener(v -> {
            v.startAnimation(AnimationUtils.loadAnimation(this, R.anim.button_click));
            if (usedSkip) {
                Toast.makeText(this, "⚠️ Bạn đã dùng Bỏ qua rồi!", Toast.LENGTH_SHORT).show();
                return;
            }
            usedSkip = true;
            skipQuestion();
        });

        // 4️⃣ Đổi câu – xáo trộn lại toàn bộ danh sách
        btnChange.setOnClickListener(v -> {
            v.startAnimation(AnimationUtils.loadAnimation(this, R.anim.button_click));
            if (usedChange) {
                Toast.makeText(this, "⚠️ Bạn đã dùng Đổi câu rồi!", Toast.LENGTH_SHORT).show();
                return;
            }
            usedChange = true;
            changeQuestion();
        });
    }

    // ================================================================
    // ⚙️ CÁC HÀM TRỢ GIÚP
    // ================================================================

    // 50/50 – loại bỏ 2 đáp án sai
    private void apply5050() {
        Question q = questionList.get(currentQuestionIndex);
        int correct = q.getCorrectAnswer();
        ArrayList<Integer> hidden = new ArrayList<>();
        Random random = new Random();

        while (hidden.size() < 2) {
            int n = random.nextInt(4) + 1;
            if (n != correct && !hidden.contains(n)) hidden.add(n);
        }

        for (int i : hidden) {
            getRadioButton(i).setEnabled(false);
            getRadioButton(i).setAlpha(0.5f);
        }

        Toast.makeText(this, "🌓 Đã loại bỏ 2 đáp án sai!", Toast.LENGTH_SHORT).show();
    }

    // Gợi ý – hé mở vài ký tự đầu của đáp án đúng
    private void showHint() {
        Question q = questionList.get(currentQuestionIndex);
        String correctText = getRadioButton(q.getCorrectAnswer()).getText().toString();
        String hintText = correctText.substring(0, Math.min(3, correctText.length())) + "...";
        Toast.makeText(this, "💡 Gợi ý: Đáp án bắt đầu bằng \"" + hintText + "\"", Toast.LENGTH_LONG).show();
    }

    // Bỏ qua câu hỏi
    private void skipQuestion() {
        if (currentQuestionIndex < questionList.size() - 1) {
            currentQuestionIndex++;
            showQuestion();
        } else {
            finishQuiz();
        }
        Toast.makeText(this, "⏭️ Bạn đã bỏ qua câu hỏi này!", Toast.LENGTH_SHORT).show();
    }

    // Đổi câu – xáo trộn danh sách
    private void changeQuestion() {
        Collections.shuffle(questionList);
        currentQuestionIndex = 0;
        showQuestion();
        Toast.makeText(this, "🔄 Danh sách câu hỏi đã được xáo trộn!", Toast.LENGTH_SHORT).show();
    }

    // ================================================================
    // ⏱️ Bộ đếm thời gian cho mỗi câu hỏi
    // ================================================================
    private void startTimer() {
        countDownTimer = new CountDownTimer(TIME_LIMIT, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeft = millisUntilFinished;
                int seconds = (int) (timeLeft / 1000);
                tvTimer.setText("⏳ " + seconds + "s");
            }

            @Override
            public void onFinish() {
                if (!isAnswerChecked) checkAnswer();
                if (currentQuestionIndex < questionList.size() - 1) {
                    currentQuestionIndex++;
                    showQuestion();
                } else {
                    finishQuiz();
                }
            }
        }.start();
    }

    // Reset lại đồng hồ khi chuyển câu
    private void resetTimer() {
        if (countDownTimer != null) countDownTimer.cancel();
        timeLeft = TIME_LIMIT;
    }

    // ================================================================
    // 🏁 Kết thúc quiz và chuyển sang ResultActivity
    // ================================================================
    private void finishQuiz() {
        if (countDownTimer != null) countDownTimer.cancel();

        Intent intent = new Intent(QuizActivity.this, ResultActivity.class);
        intent.putExtra("score", score);
        intent.putExtra("total", questionList.size());
        intent.putExtra("playerName", playerName);
        intent.putExtra("category", category);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        if (countDownTimer != null) countDownTimer.cancel();
        super.onDestroy();
    }
}
