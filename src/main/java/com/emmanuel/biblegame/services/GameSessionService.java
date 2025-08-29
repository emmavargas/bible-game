package com.emmanuel.biblegame.services;

import com.emmanuel.biblegame.dtos.*;
import com.emmanuel.biblegame.entities.BibleExercise;
import com.emmanuel.biblegame.entities.GameExercise;
import com.emmanuel.biblegame.entities.GameSession;
import com.emmanuel.biblegame.entities.User;
import com.emmanuel.biblegame.enums.Difficulty;
import com.emmanuel.biblegame.repositories.BibleExerciseRepository;
import com.emmanuel.biblegame.repositories.GameExerciseRepository;
import com.emmanuel.biblegame.repositories.GameSessionRepository;
import com.emmanuel.biblegame.repositories.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class GameSessionService {

    private final GameSessionRepository gameSessionRepository;
    private final BibleExerciseRepository bibleExerciseRepository;
    private final GameExerciseRepository gameExerciseRepository;
    private final UserRepository userRepository;

    public GameSessionService(GameSessionRepository gameSessionRepository, BibleExerciseRepository bibleExerciseRepository, GameExerciseRepository gameExerciseRepository, UserRepository userRepository) {
        this.gameSessionRepository = gameSessionRepository;
        this.bibleExerciseRepository = bibleExerciseRepository;
        this.gameExerciseRepository = gameExerciseRepository;

        this.userRepository = userRepository;
    }


    @Transactional
    public GameResponseDto startGameSession(GameSessionStartDto gameSessionStartDto) {

        String username = SecurityContextHolder.getContext().getAuthentication().getName();

        User user = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found"));

        GameSession gameSession = new GameSession();
        gameSession.setDifficulty(gameSessionStartDto.getDifficulty());
        gameSession.setScore(0);
        gameSession.setTotalQuestion(0);
        gameSession.setCorrectAnswerCount(0);
        gameSession.setIncorrectAnswerCount(0);
        gameSession.setNotAnsweredCount(0);
        gameSession.setCurrentIndex(0);
        gameSession.setFinished(false);
        gameSession.setUser(user);

        List<Integer> orderQuestion = orderQuestion(gameSessionStartDto.getDifficulty());
        gameSession.setOrderQuestion(orderQuestion);

        int lives;
        switch (gameSessionStartDto.getDifficulty()) {
            case EASY -> lives = 3;
            case MEDIUM -> lives = 2;
            case HARD -> lives = 1;
            default -> lives = 3;
        }
        gameSession.setRemainingLives(lives);

        // Obtener primera pregunta
        QuestionDto firstQuestion = getBibleExercise(orderQuestion.get(0));

        // Guardar sesión
        gameSessionRepository.save(gameSession);

        // Armar respuesta inicial
        GameResponseDto gameResponseDto = new GameResponseDto();
        gameResponseDto.setFinished(false);
        gameResponseDto.setScore(gameSession.getScore());
        gameResponseDto.setLives(gameSession.getRemainingLives());
        gameResponseDto.setDifficulty(gameSessionStartDto.getDifficulty());
        gameResponseDto.setCurrentIndex(gameSession.getCurrentIndex());
        gameResponseDto.setTotalQuestion(gameSession.getTotalQuestion());
        gameResponseDto.setCorrect(false); // aún no hay respuesta
        gameResponseDto.setQuestionDto(firstQuestion);
        gameResponseDto.setGameOverDto(null);
        gameResponseDto.setIdSession(gameSession.getId());

        return gameResponseDto;
    }


    public QuestionDto getBibleExercise(long id) {
        BibleExercise bibleExercise = bibleExerciseRepository.findById(id).orElseThrow(() -> new RuntimeException("Bible exercise not found"));

        QuestionDto questionDto = new QuestionDto();
        questionDto.setIdBibleExercise(bibleExercise.getId());
        questionDto.setQuestion(bibleExercise.getQuestion());
        questionDto.setBibleVerseAnswer(bibleExercise.getBibleVerseAnswer());
        questionDto.setBibleVersionL(bibleExercise.getBibleVersionL());
        questionDto.setAnswerLength(bibleExercise.getAnswer().length());
        return questionDto;
    }


    public List<Integer> orderQuestion(Difficulty difficulty){
        List<Integer> order;
        order = bibleExerciseRepository.findAllByDifficulty(difficulty)
                .stream().map(bibleExercise -> (int)bibleExercise.getId()).collect(Collectors.toList());
        Collections.shuffle(order);;

        return order;
    }

    @Transactional
    public GameResponseDto getNextQuestion(AnswerDto answerDto) {

        GameResponseDto gameResponseDto = new GameResponseDto();
        GameSession gameSession = gameSessionRepository.findById(answerDto.getIdSession())
                .orElseThrow(() -> new RuntimeException("Game session not found" + answerDto.getIdSession() + answerDto.getAnswer()));

        int numberQuestion = gameSession.getCurrentIndex();
        long idQuestion = gameSession.getOrderQuestion().get(numberQuestion);

        BibleExercise bibleExercise = bibleExerciseRepository.findById(idQuestion)
                .orElseThrow(() -> new RuntimeException("Bible exercise not found"));

        boolean correctAnswer = bibleExercise.getAnswer().toLowerCase()
                .equalsIgnoreCase(answerDto.getAnswer());

        // Guardar la respuesta en GameExercise
        GameExercise gameExercise = new GameExercise();
        gameExercise.setBibleExercise(bibleExercise);
        gameExercise.setAnswer(answerDto.getAnswer().toLowerCase());
        gameExercise.setCorrectAnswer(correctAnswer);
        gameExercise.setNotAnswered(false);
        gameExercise.setGameSession(gameSession);
        gameExerciseRepository.save(gameExercise);

        // Actualizar estadísticas
        gameSession.setTotalQuestion(gameSession.getTotalQuestion() + 1);
        numberQuestion++;
        gameSession.setCurrentIndex(numberQuestion);

        if (correctAnswer) {
            gameSession.setScore(gameSession.getScore() + 10);
            gameSession.setCorrectAnswerCount(gameSession.getCorrectAnswerCount() + 1);
        } else {
            gameSession.setIncorrectAnswerCount(gameSession.getIncorrectAnswerCount() + 1);
            gameSession.setRemainingLives(gameSession.getRemainingLives() - 1);
            gameResponseDto.setCorrectAnswer(bibleExercise.getAnswer());

        }

        // Guardar cambios en la sesión
        gameSessionRepository.save(gameSession);

        // Setear datos comunes en la respuesta
        gameResponseDto.setScore(gameSession.getScore());
        gameResponseDto.setLives(gameSession.getRemainingLives());
        gameResponseDto.setDifficulty(gameSession.getDifficulty());
        gameResponseDto.setCurrentIndex(gameSession.getCurrentIndex());
        gameResponseDto.setTotalQuestion(gameSession.getTotalQuestion());
        gameResponseDto.setCorrect(correctAnswer);
        gameResponseDto.setFinished(false);
        gameResponseDto.setIdSession(gameSession.getId());


        // Validar si terminó el juego
        if (gameSession.getRemainingLives() == 0 || numberQuestion >= gameSession.getOrderQuestion().size()) {
            gameSession.setFinished(true);
            gameSessionRepository.save(gameSession);
            gameResponseDto.setFinished(true);
            gameResponseDto.setGameOverDto(getFinalScore(gameSession));
            gameResponseDto.setQuestionDto(null);
            return gameResponseDto;
        }

        // Siguiente pregunta
        long idBibleExercise = gameSession.getOrderQuestion().get(numberQuestion);
        gameResponseDto.setQuestionDto(getBibleExercise(idBibleExercise));

        return gameResponseDto;
    }


    public GameOverDto getFinalScore(GameSession gameSession){
        GameOverDto response = new GameOverDto();
        response.setScore(gameSession.getScore());
        response.setCorrectAnswerCount(gameSession.getCorrectAnswerCount());
        response.setIncorrectAnswerCount(gameSession.getIncorrectAnswerCount());
        response.setNotAnsweredCount(gameSession.getNotAnsweredCount());

        return response;
    }


    @Transactional(readOnly = true)
    public GameResponseDto getSessionState(Long idSession) {
        GameSession gameSession = gameSessionRepository.findById(idSession)
                .orElseThrow(() -> new RuntimeException("Game session not found: " + idSession));

        GameResponseDto response = new GameResponseDto();
        response.setScore(gameSession.getScore());
        response.setLives(gameSession.getRemainingLives());
        response.setDifficulty(gameSession.getDifficulty());
        response.setCurrentIndex(gameSession.getCurrentIndex());
        response.setTotalQuestion(gameSession.getTotalQuestion());
        response.setCorrect(false); // No hay respuesta en curso
        response.setIdSession(gameSession.getId());
        response.setFinished(gameSession.isFinished());


        if (gameSession.isFinished()) {
            throw new RuntimeException("Game exceptionFinished");
        }
        long idBibleExercise = gameSession.getOrderQuestion().get(gameSession.getCurrentIndex());
        response.setQuestionDto(getBibleExercise(idBibleExercise));
        return response;
    }


}
