package com.test;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import com.zz.QuestionDao;
import com.zz.Product;
import com.zz.ProductDao;
import com.zz.Question;
import com.zz.User;
import com.zz.UserDao;

public class Test {
    public static void main(String[] args) {
        testProductDao();
    }

    public static void testProductDao() {
        int farmerId = 14;
        Product product = new Product();
        product.setFarmerId(farmerId);
        product.setName("山东寿光青椒");
        product.setCategory("蔬菜");
        product.setStock(500);
        product.setPrice(new BigDecimal("3.99"));

        System.err.println("添加农产品");
        ProductDao.addProduct(product);

        System.err.println("获取我的农产品");
        List<Product> productList = ProductDao.getProductsByFarmerId(farmerId);
        System.out.println("我的农产品：" + productList.size());

        System.err.println("获取我的问题");
        List<Question> questionList = QuestionDao.getQuestionsByFarmerId(farmerId);
        System.out.println("我的问题：" + questionList.size());

        System.err.println("获取所有的农产品");
        List<Question> allQuestions = QuestionDao.getAllQuestions();
        System.out.println("全部问题数量：" + allQuestions.size());
    }

    public static void testQuestionDao() {
        int testExpertId = 16;
        int testQuestionId = 1;
        testGetPendingQuestions(testExpertId);
        testSubmitAnswer(testQuestionId, testExpertId, "这是测试回答：建议使用生物农药，避免污染土壤。");
        testGetAnsweredQuestions(testExpertId);
        testGetAllQuestions();
        testGetSubmitQuestions(14);
    }

    public static void testGetPendingQuestions(int expertId) {
        System.out.println("\n--- 测试获取待回答问题 ---");
        try {
            List<Question> pendingQuestions = QuestionDao.getPendingQuestionsByExpertId(expertId);
            System.out.println("待回答问题数量：" + pendingQuestions.size());

            for (Question q : pendingQuestions) {
                System.out.println("问题ID：" + q.getId() +
                        "，标题：" + q.getTitle() +
                        "，提问人：" + q.getFarmerName() +
                        "，时间：" + q.getCreateTime());
            }
        } catch (Exception e) {
            System.err.println("获取待回答问题失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void testGetAnsweredQuestions(int expertId) {
        System.out.println("\n--- 测试获取已回答问题 ---");
        try {
            List<Question> answeredQuestions = QuestionDao.getAnsweredQuestionsByExpertId(expertId);
            System.out.println("已回答问题数量：" + answeredQuestions.size());

            for (Question q : answeredQuestions) {
                System.out.println("问题ID：" + q.getId() +
                        "，标题：" + q.getTitle() +
                        "，回答内容：" + q.getAnswerContent() +
                        "，回答时间：" + q.getAnswerTime());
            }
        } catch (Exception e) {
            System.err.println("获取已回答问题失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void testGetSubmitQuestions(int farmer_id) {
        System.out.println("\n--- 测试该农民提交的问题 ---");
        try {
            List<Question> pendingQuestions = QuestionDao.getQuestionsByFarmerId(farmer_id);
            System.out.println("提交的问题数量：" + pendingQuestions.size());

            for (Question q : pendingQuestions) {
                System.out.println("问题ID：" + q.getId() +
                        "，标题：" + q.getTitle() +
                        "，回答人：" + q.getExpertName() +
                        "，时间：" + q.getCreateTime());
            }
        } catch (Exception e) {
            System.err.println("获取提交问题失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void testGetAllQuestions() {
        System.out.println("\n--- 测试获取全部问题 ---");
        try {
            List<Question> allQuestions = QuestionDao.getAllQuestions();
            System.out.println("全部问题数量：" + allQuestions.size());

            for (Question q : allQuestions) {
                System.out.println("问题ID：" + q.getId() +
                        "，标题：" + q.getTitle() +
                        "，状态：" + (q.getAnswerStatus() ? "已回答" : "未回答") +
                        "，专家：" + (q.getExpertName() != null ? q.getExpertName() : "未指定"));
            }
        } catch (Exception e) {
            System.err.println("获取全部问题失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void testSubmitAnswer(int questionId, int expertId, String answerContent) {
        System.out.println("\n--- 测试提交回答 ---");
        try {
            boolean success = QuestionDao.submitAnswer(questionId, expertId, answerContent);
            if (success) {
                System.out.println("提交回答成功！问题ID：" + questionId + "，回答内容：" + answerContent);
            } else {
                System.out.println("提交回答失败！问题ID：" + questionId + "（可能问题不存在或已被回答）");
            }
        } catch (Exception e) {
            System.err.println("提交回答异常：" + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void testRegister() throws IOException {
        User existingUser = new User();
        existingUser.setUsername("validUser");
        existingUser.setPassword("validPass");
        existingUser.setPhone("13800138000");
        existingUser.setRole("13800138000");
        existingUser.setRegisterTime("2023-10-01 10:00:00");
        // 验证用户名是否存在
        if (UserDao.isUsernameExists(existingUser.getUsername())) {
            System.out.println("已经存在用户");
            return;
        }
        System.out.println("添加用户");
        UserDao.addUser(existingUser);
    }

    public static void testLogin() throws IOException {
        User user = UserDao.getUserByUsernameAndPassword("validUser", "validPass");
        System.out.println("登录结果： " + user);
    }

}
