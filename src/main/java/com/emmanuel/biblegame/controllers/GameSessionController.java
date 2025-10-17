package com.emmanuel.biblegame.controllers;

import com.emmanuel.biblegame.dtos.*;
import com.emmanuel.biblegame.services.GameSessionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/game-session")
public class GameSessionController {

    private final GameSessionService gameSessionService;

    public GameSessionController(GameSessionService gameSessionService) {
        this.gameSessionService = gameSessionService;
    }


    @PostMapping("/start")
    public ResponseEntity<?> startGameSession(@RequestBody GameSessionStartDto gameSessionStartDto) {

        try{
            GameResponseDto gameResponseDto = gameSessionService.startGameSession(gameSessionStartDto);
            return ResponseEntity.ok(gameResponseDto);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }

    }

    @PostMapping("/nextQuestion")
    public ResponseEntity<?> nextQuestion(@RequestBody AnswerDto answerDto) {
        GameResponseDto response = gameSessionService.getNextQuestion(answerDto);
            return ResponseEntity.ok(response);
    }

//    @PostMapping()
//    public ResponseEntity<?> getGameSession(@RequestBody IdSessionDto idSession) {
//        try {
//            GameResponseDto responseDto = gameSessionService.getSessionState(idSession.getIdSession());
//            return ResponseEntity.ok(responseDto);
//        }catch (RuntimeException e) {
//            return ResponseEntity.badRequest().body(e.getMessage());
//        }
//
//    }
}
