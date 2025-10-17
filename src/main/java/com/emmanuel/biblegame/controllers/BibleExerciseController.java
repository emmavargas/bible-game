package com.emmanuel.biblegame.controllers;

import com.emmanuel.biblegame.entities.BibleExercise;
import com.emmanuel.biblegame.services.BibleExerciseService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/bible-exercise")
public class BibleExerciseController {

    private final BibleExerciseService bibleExerciseService;

    public BibleExerciseController(BibleExerciseService bibleExerciseService) {
        this.bibleExerciseService = bibleExerciseService;
    }

    @PostMapping("/save")
    public ResponseEntity<?> saveBibleExercise(@RequestBody BibleExercise bibleExercise) {
        BibleExercise exerciseData = bibleExerciseService.save(bibleExercise);
        return ResponseEntity.ok(exerciseData);
    }
    @PostMapping("/save-all")
    public ResponseEntity<?> saveBibleExercises(@RequestBody List<BibleExercise> bibleExercises) {
        List<BibleExercise> exerciseData = bibleExerciseService.saveAll(bibleExercises);
        return ResponseEntity.ok(exerciseData);
    }
}
