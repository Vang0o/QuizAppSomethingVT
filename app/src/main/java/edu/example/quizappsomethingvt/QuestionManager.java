package edu.example.quizappsomethingvt;


public class QuestionManager {
    private String questionText;
    private int correctAnswer;
    private String[] answerOptions;


    public QuestionManager(String questionText, String[] answerOptions, int correctAnswer) {
        this.questionText = questionText;
        this.correctAnswer = correctAnswer;
        this.answerOptions = answerOptions;

    }

    public String getQuestionText() {
        return questionText;
    }

    public String[] getAnswerOptions() {
        return answerOptions;
    }

    public int getCorrectAnswer() {
        return correctAnswer;
    }
}



