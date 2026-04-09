package com.abhi.quiz_service.services;

import com.abhi.quiz_service.dao.QuizDao;
import com.abhi.quiz_service.feign.QuizInterface;
import com.abhi.quiz_service.model.Question;
import com.abhi.quiz_service.model.QuestionWrapper;
import com.abhi.quiz_service.model.Quiz;
import com.abhi.quiz_service.model.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class QuizService {

    @Autowired
    QuizDao quizDao;
    @Autowired
    QuizInterface quizInterface;

    public ResponseEntity<String> createQuiz(String category, int numQ, String title) {
        // Call the generate url from the question-service using Rest Template
        // http://localhost:8080/question/generate
        List<Integer> questions = quizInterface.generateQuestionsForQuiz(category, numQ).getBody();
        Quiz quiz = new Quiz();
        quiz.setQuestionIds(questions);
        quiz.setTitle(title);
        quizDao.save(quiz);
        return ResponseEntity.ok("Quiz created successfully");
    }

    public ResponseEntity<List<QuestionWrapper>> getQuizQuestions(Integer id) {
        Quiz quiz = quizDao.findById(id).get();
        List<Integer> questionIds = quiz.getQuestionIds();
        ResponseEntity<List<QuestionWrapper>> questions = quizInterface.getQuestions(questionIds);
        return questions;
    }

    public ResponseEntity<Integer> calculateResult(Integer id, List<Response> responses) {
         ResponseEntity<Integer> score = quizInterface.getScore(responses);
         return score;
    }
}
