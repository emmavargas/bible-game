package com.emmanuel.biblegame;


import com.emmanuel.biblegame.entities.BibleExercise;
import com.emmanuel.biblegame.repositories.BibleExerciseRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.List;

@Component
public class DataInitializer {

    private final BibleExerciseRepository bibleExerciseRepository;

    public DataInitializer(BibleExerciseRepository bibleExerciseRepository) {
        this.bibleExerciseRepository = bibleExerciseRepository;
    }

    @PostConstruct
    public void init() {
        if (bibleExerciseRepository.count() == 0) {
            try {
                ObjectMapper mapper = new ObjectMapper();
                InputStream inputStream = new ClassPathResource("data/preguntas.json").getInputStream();

                List<BibleExercise> exercises = mapper.readValue(
                        inputStream,
                        new TypeReference<List<BibleExercise>>() {}
                );

                bibleExerciseRepository.saveAll(exercises);
                System.out.println("✅ Se cargaron " + exercises.size() + " ejercicios desde preguntas.json");
            } catch (Exception e) {
                System.err.println("❌ Error al cargar preguntas.json: " + e.getMessage());
            }
        } else {
            System.out.println("ℹ️ Ya existen ejercicios en la base de datos. No se cargan datos iniciales.");
        }
    }
}
