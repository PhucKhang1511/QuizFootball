package com.example.footballquiz;

/**
 * 🧩 Lớp Question – Đại diện cho một câu hỏi trong trò chơi Football Quiz
 *
 * Mỗi đối tượng Question gồm:
 *   - Nội dung câu hỏi
 *   - 4 lựa chọn trả lời
 *   - Vị trí đáp án đúng (1–4)
 *
 * Dữ liệu được lấy từ cơ sở dữ liệu (SQLite) thông qua DBHelper.java
 */
public class Question {

    // ================================
    // 🔹 Khai báo thuộc tính (final: không thay đổi sau khi tạo)
    // ================================
    private final String question;       // Nội dung câu hỏi
    private final String option1;        // Đáp án A
    private final String option2;        // Đáp án B
    private final String option3;        // Đáp án C
    private final String option4;        // Đáp án D
    private final int correctAnswer;     // Vị trí đáp án đúng (1-4)

    // ================================
    // 🏗️ Constructor – Hàm khởi tạo đối tượng Question
    // ================================
    public Question(String question, String option1, String option2,
                    String option3, String option4, int correctAnswer) {
        this.question = question;
        this.option1 = option1;
        this.option2 = option2;
        this.option3 = option3;
        this.option4 = option4;
        this.correctAnswer = correctAnswer;
    }

    // ================================
    // 📖 Các phương thức Getter – lấy dữ liệu ra sử dụng
    // ================================
    /** @return Trả về nội dung câu hỏi */
    public String getQuestion() { return question; }

    /** @return Trả về nội dung đáp án thứ 1 */
    public String getOption1() { return option1; }

    /** @return Trả về nội dung đáp án thứ 2 */
    public String getOption2() { return option2; }

    /** @return Trả về nội dung đáp án thứ 3 */
    public String getOption3() { return option3; }

    /** @return Trả về nội dung đáp án thứ 4 */
    public String getOption4() { return option4; }

    /** @return Trả về chỉ số đáp án đúng (1–4) */
    public int getCorrectAnswer() { return correctAnswer; }
}
