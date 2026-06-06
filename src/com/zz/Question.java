package com.zz;

public class Question {
    private int id; // 问题ID
    private Integer farmerId; // 农民ID
    private String farmerName; // 农民姓名
    private Integer expertId; // 专家ID
    private String expertName; // 专家姓名
    private String title; // 问题标题
    private String content; // 问题内容
    private Boolean answerStatus; // 回答状态（true=已回答，false=未回答）
    private String answerContent; // 回答内容
    private String createTime; // 提问时间
    private String answerTime; // 回答时间

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Integer getFarmerId() {
        return farmerId;
    }

    public void setFarmerId(Integer farmerId) {
        this.farmerId = farmerId;
    }

    public String getFarmerName() {
        return farmerName;
    }

    public void setFarmerName(String farmerName) {
        this.farmerName = farmerName;
    }

    public Integer getExpertId() {
        return expertId;
    }

    public void setExpertId(Integer expertId) {
        this.expertId = expertId;
    }

    public String getExpertName() {
        return expertName;
    }

    public void setExpertName(String expertName) {
        this.expertName = expertName;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Boolean getAnswerStatus() {
        return answerStatus;
    }

    public void setAnswerStatus(Boolean answerStatus) {
        this.answerStatus = answerStatus;
    }

    public String getAnswerContent() {
        return answerContent;
    }

    public void setAnswerContent(String answerContent) {
        this.answerContent = answerContent;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public String getAnswerTime() {
        return answerTime;
    }

    public void setAnswerTime(String answerTime) {
        this.answerTime = answerTime;
    }
}
