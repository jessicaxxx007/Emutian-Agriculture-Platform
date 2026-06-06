package com.zz;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class QuestionDao {

    public static boolean addQuestion(Question question) {
        String sql = "INSERT INTO question " +
                "(farmer_id, expert_id, title, content, answer_status, create_time) VALUES (?, ?, ?, ?, ?, ?)";
        int rows = DBUtils.executeUpdate(sql, question.getFarmerId(), question.getExpertId(),
                question.getTitle(), question.getContent(), question.getAnswerStatus(), question.getCreateTime());
        return rows > 0;
    }

    // 获取指定专家的待回答问题（未回答且指定给该专家或所有专家）
    public static List<Question> getPendingQuestionsByExpertId(int expertId) {
        String sql = "SELECT q.*, u.username AS farmer_name FROM question q " +
                "LEFT JOIN user u ON q.farmer_id = u.id " +
                "WHERE q.answer_status = false AND (q.expert_id = ? OR q.expert_id IS NULL) " +
                "ORDER BY q.create_time DESC";
        return DBUtils.executeQuery(sql, rs -> {
            List<Question> questions = new ArrayList<>();
            while (rs.next()) {
                Question question = parseQuestionFromResultSet(rs);
                question.setFarmerName(rs.getString("farmer_name"));
                questions.add(question);
            }
            return questions;
        }, expertId);
    }

    // 获取指定专家已回答的问题
    public static List<Question> getAnsweredQuestionsByExpertId(int expertId) {
        String sql = "SELECT q.*, u.username AS farmer_name FROM question q " +
                "LEFT JOIN user u ON q.farmer_id = u.id " +
                "WHERE q.answer_status = true AND q.expert_id = ? " +
                "ORDER BY q.answer_time DESC";
        return DBUtils.executeQuery(sql, rs -> {
            List<Question> questions = new ArrayList<>();
            while (rs.next()) {
                Question question = parseQuestionFromResultSet(rs);
                question.setFarmerName(rs.getString("farmer_name"));
                questions.add(question);
            }
            return questions;
        }, expertId);
    }

    // 按条件查询问题
    public static List<Question> getQuestionsByCondition(String keyword, String status) {
        String sql = "SELECT q.*, u1.username AS farmer_name, u2.username AS expert_name FROM question q "
                + "LEFT JOIN user u1 ON q.farmer_id = u1.id LEFT JOIN user u2 ON q.expert_id = u2.id "
                + "WHERE 1 = 1 ";
        if ("unanswered".equals(status)) {
            sql += "AND q.answer_status = false ";
        } else if ("answered".equals(status)) {
            sql += "AND q.answer_status = true ";
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql += "AND (q.title LIKE CONCAT('%', ?, '%') OR q.content LIKE CONCAT('%', ?, '%')) ";
        }
        return DBUtils.executeQuery(sql, rs -> {
            List<Question> questions = new ArrayList<>();
            while (rs.next()) {
                Question question = parseQuestionFromResultSet(rs);
                question.setFarmerName(rs.getString("farmer_name"));
                question.setExpertName(rs.getString("expert_name"));
                questions.add(question);
            }
            return questions;
        }, keyword != null && !keyword.trim().isEmpty() ? new Object[] { keyword.trim(), keyword.trim() }
                : new Object[] {});
    }

    // 获取指定农民的问题
    public static List<Question> getQuestionsByFarmerId(int farmerId) {
        String sql = "SELECT q.*, u.username AS expert_name FROM question q " +
                "LEFT JOIN user u ON q.expert_id = u.id " +
                "WHERE q.farmer_id = ? ORDER BY create_time DESC";
        return DBUtils.executeQuery(sql, rs -> {
            List<Question> questions = new ArrayList<>();
            while (rs.next()) {
                Question question = parseQuestionFromResultSet(rs);
                question.setExpertName(rs.getString("expert_name"));
                questions.add(question);
            }
            return questions;
        }, farmerId);
    }

    // 获取所有问题（包含已回答和未回答）
    public static List<Question> getAllQuestions() {
        String sql = "SELECT q.*, u1.username AS farmer_name, u2.username AS expert_name FROM question q " +
                "LEFT JOIN user u1 ON q.farmer_id = u1.id LEFT JOIN user u2 ON q.expert_id = u2.id " +
                "ORDER BY q.create_time DESC";
        return DBUtils.executeQuery(sql, rs -> {
            List<Question> questions = new ArrayList<>();
            while (rs.next()) {
                Question question = parseQuestionFromResultSet(rs);
                question.setFarmerName(rs.getString("farmer_name"));
                question.setExpertName(rs.getString("expert_name"));
                questions.add(question);
            }
            return questions;
        });
    }

    // 专家提交回答
    public static boolean submitAnswer(int questionId, int expertId, String answerContent) {
        String sql = "UPDATE question SET expert_id = ?, answer_status = true, answer_content = ?, " +
                "answer_time = NOW() WHERE id = ?";
        int rows = DBUtils.executeUpdate(sql, expertId, answerContent, questionId);
        return rows > 0;
    }

    // 从ResultSet解析Question对象
    private static Question parseQuestionFromResultSet(ResultSet rs) throws SQLException {
        Question question = new Question();
        question.setId(rs.getInt("id"));
        question.setFarmerId(rs.getInt("farmer_id"));
        question.setExpertId(rs.getInt("expert_id"));
        question.setTitle(rs.getString("title"));
        question.setContent(rs.getString("content"));
        question.setAnswerStatus(rs.getBoolean("answer_status"));
        question.setAnswerContent(rs.getString("answer_content"));
        question.setCreateTime(rs.getString("create_time"));
        question.setAnswerTime(rs.getString("answer_time"));
        return question;
    }
}