package com.example.footballquiz;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

/**
 * 💾 Lớp DBHelper – Quản lý cơ sở dữ liệu SQLite cho ứng dụng Football Quiz
 * Ứng dụng có 2 bảng chính:
 *   1️⃣ questions – lưu trữ câu hỏi, đáp án và chủ đề
 *   2️⃣ scores – lưu tên người chơi và điểm số
 */
public class DBHelper extends SQLiteOpenHelper {

    // 🗂️ Tên file cơ sở dữ liệu
    private static final String DATABASE_NAME = "football_quiz.db";

    // 🔢 Phiên bản cơ sở dữ liệu (tăng lên khi thay đổi cấu trúc)
    private static final int DATABASE_VERSION = 3;

    // 🧩 Tên các bảng
    private static final String TABLE_QUESTIONS = "questions";
    private static final String TABLE_SCORES = "scores";

    // ⚙️ Hàm khởi tạo DBHelper – truyền context để tạo database
    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // =====================================================
    // 🏗️ TẠO CÁC BẢNG LẦN ĐẦU KHI DATABASE CHƯA TỒN TẠI
    // =====================================================
    @Override
    public void onCreate(SQLiteDatabase db) {

        // 📘 Bảng câu hỏi
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_QUESTIONS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +        // Khóa chính tự động tăng
                "question TEXT NOT NULL, " +                      // Nội dung câu hỏi
                "option1 TEXT NOT NULL, " +                       // Đáp án 1
                "option2 TEXT NOT NULL, " +                       // Đáp án 2
                "option3 TEXT NOT NULL, " +                       // Đáp án 3
                "option4 TEXT NOT NULL, " +                       // Đáp án 4
                "correctAnswer INTEGER NOT NULL, " +              // Câu trả lời đúng (1-4)
                "category TEXT NOT NULL)");                       // Chủ đề (World Cup, Cầu thủ,...)

        // 📘 Bảng lưu điểm của người chơi
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_SCORES + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +        // Khóa chính
                "playerName TEXT NOT NULL, " +                    // Tên người chơi
                "score INTEGER NOT NULL)");                       // Điểm đạt được

        // ✅ Thêm dữ liệu mặc định ngay khi tạo database
        insertDefaultQuestions(db);
    }

    // =====================================================
    // 🔁 NÂNG CẤP DATABASE KHI PHIÊN BẢN THAY ĐỔI
    // =====================================================
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Xóa bảng cũ nếu tồn tại
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_QUESTIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SCORES);

        // Tạo lại bảng mới và chèn dữ liệu mặc định
        onCreate(db);
    }

    // =====================================================
    // 🧠 THÊM CÂU HỎI MẶC ĐỊNH VÀO DATABASE
    // =====================================================
    private void insertDefaultQuestions(SQLiteDatabase db) {
        // Dữ liệu mẫu cho chủ đề "World Cup"
        insert(db, "Đội nào vô địch World Cup 2022?", "Pháp", "Argentina", "Brazil", "Đức", 2, "World Cup");
        insert(db, "Ai là cầu thủ ghi nhiều bàn nhất lịch sử World Cup?", "Klose", "Messi", "Ronaldo", "Pele", 1, "World Cup");
        // 👉 (Rút gọn phần còn lại vì rất dài, vẫn giữ nguyên trong project của bạn)
        // Bạn có thể chèn thêm câu hỏi khác tùy thích tại đây.
    }

    // =====================================================
    // ➕ HÀM HỖ TRỢ THÊM CÂU HỎI VÀO BẢNG QUESTIONS
    // =====================================================
    private void insert(SQLiteDatabase db, String question, String o1, String o2, String o3, String o4, int correct, String category) {
        ContentValues values = new ContentValues();
        values.put("question", question);
        values.put("option1", o1);
        values.put("option2", o2);
        values.put("option3", o3);
        values.put("option4", o4);
        values.put("correctAnswer", correct);
        values.put("category", category);

        // 📝 Thực hiện chèn dữ liệu vào bảng "questions"
        db.insert(TABLE_QUESTIONS, null, values);
    }

    // =====================================================
    // 📚 LẤY DANH SÁCH CÂU HỎI THEO CHỦ ĐỀ NGẪU NHIÊN
    // =====================================================
    public ArrayList<Question> getQuestionsByCategory(String category, int limit) {
        ArrayList<Question> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor;

        // Nếu người chơi chọn “Tất cả” thì lấy ngẫu nhiên từ mọi chủ đề
        if (category.equals("Tất cả")) {
            cursor = db.rawQuery("SELECT * FROM " + TABLE_QUESTIONS +
                    " ORDER BY RANDOM() LIMIT ?", new String[]{String.valueOf(limit)});
        } else {
            // Ngược lại, chỉ lấy câu hỏi thuộc chủ đề đã chọn
            cursor = db.rawQuery("SELECT * FROM " + TABLE_QUESTIONS +
                    " WHERE category = ? ORDER BY RANDOM() LIMIT ?", new String[]{category, String.valueOf(limit)});
        }

        // 🧩 Đọc từng dòng dữ liệu trong Cursor và thêm vào danh sách Question
        if (cursor.moveToFirst()) {
            do {
                list.add(new Question(
                        cursor.getString(cursor.getColumnIndexOrThrow("question")),
                        cursor.getString(cursor.getColumnIndexOrThrow("option1")),
                        cursor.getString(cursor.getColumnIndexOrThrow("option2")),
                        cursor.getString(cursor.getColumnIndexOrThrow("option3")),
                        cursor.getString(cursor.getColumnIndexOrThrow("option4")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("correctAnswer"))
                ));
            } while (cursor.moveToNext());
        }

        // 🔒 Đóng Cursor và Database sau khi đọc xong
        cursor.close();
        db.close();

        return list; // ✅ Trả về danh sách câu hỏi
    }

    // =====================================================
    // 💾 LƯU ĐIỂM CỦA NGƯỜI CHƠI SAU KHI HOÀN THÀNH QUIZ
    // =====================================================
    public void saveScore(String playerName, int score) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("playerName", playerName);
        values.put("score", score);

        // 📝 Chèn dữ liệu vào bảng scores
        db.insert(TABLE_SCORES, null, values);
        db.close();
    }

    // =====================================================
    // 🏆 LẤY DANH SÁCH 5 NGƯỜI CHƠI CÓ ĐIỂM CAO NHẤT
    // =====================================================
    public ArrayList<String> getTopScores() {
        ArrayList<String> topList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // 🔍 Câu truy vấn: Sắp xếp điểm giảm dần, lấy 5 người đầu tiên
        Cursor cursor = db.rawQuery("SELECT playerName, score FROM " + TABLE_SCORES +
                " ORDER BY score DESC LIMIT 5", null);

        // 📊 Đọc từng dòng và định dạng hiển thị “Tên — Điểm”
        if (cursor.moveToFirst()) {
            do {
                String player = cursor.getString(cursor.getColumnIndexOrThrow("playerName"));
                int score = cursor.getInt(cursor.getColumnIndexOrThrow("score"));
                topList.add(player + " — " + score + " điểm");
            } while (cursor.moveToNext());
        }

        // 🔒 Đóng lại tài nguyên sau khi đọc xong
        cursor.close();
        db.close();

        return topList; // ✅ Trả về danh sách top người chơi
    }
}
