package com.emmanuel.biblegame.services;

import com.emmanuel.biblegame.dtos.ranking.*;
import com.emmanuel.biblegame.entities.GameSession;
import com.emmanuel.biblegame.entities.User;
import com.emmanuel.biblegame.enums.Difficulty;
import com.emmanuel.biblegame.repositories.GameSessionRepository;
import com.emmanuel.biblegame.repositories.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class RankingsService {
    private final UserRepository userRepository;
    private final GameSessionRepository gameSessionRepository;

    public RankingsService(UserRepository userRepository, GameSessionRepository gameSessionRepository) {
        this.userRepository = userRepository;
        this.gameSessionRepository = gameSessionRepository;
    }


    @Transactional(readOnly = true)
    public PageDto<RankingDto> getRanking(RankingRequestDto rankingRequestDto) {
        Sort sort = Sort.by(Sort.Direction.DESC, "score").and(Sort.by(Sort.Direction.ASC, "finished"));

        Pageable pageable = PageRequest.of(rankingRequestDto.getPage(), rankingRequestDto.getSize(), sort);
        Page<GameSession> pageRanking = gameSessionRepository.getRankingByDifficulty(rankingRequestDto.getDifficulty().toString(),pageable);

        AtomicInteger startRank = new AtomicInteger(rankingRequestDto.getPage() * rankingRequestDto.getSize() + 1);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        List<RankingDto> content = pageRanking.getContent().stream().map(
                ranking -> new RankingDto(
                        ranking.getId(),
                        ranking.getUser().getUsername(),
                        ranking.getScore(),
                        ranking.getStartedAt().format(formatter),
                        startRank.getAndIncrement()
                )
        ).toList();
        return new PageDto<>(
                content,
                pageRanking.getNumber(),
                pageRanking.getSize(),
                pageRanking.getTotalElements(),
                pageRanking.getTotalPages(),
                pageRanking.isFirst(),
                pageRanking.isLast(),
                rankingRequestDto.getDifficulty().toString()
        );
    }

    @Transactional(readOnly = true)
    public RankingsProfileDto getRankingsProfile(){
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found"));
        Optional<GameSession> gameSessionEasy = gameSessionRepository.getRankingUser(Difficulty.EASY.toString(), user.getId());
        Optional<GameSession> gameSessionMedium = gameSessionRepository.getRankingUser(Difficulty.MEDIUM.toString(), user.getId());
        Optional<GameSession> gameSessionHard = gameSessionRepository.getRankingUser(Difficulty.HARD.toString(), user.getId());

        RankingProfileDto easy = gameSessionEasy
                .map(gs -> new RankingProfileDto(true, gs.getDifficulty().toString(), gs.getScore()))
                .orElse(new RankingProfileDto(false, Difficulty.EASY.toString(), 0));
        RankingProfileDto medium = gameSessionMedium
                .map(gs -> new RankingProfileDto(true, gs.getDifficulty().toString(), gs.getScore()))
                .orElse(new RankingProfileDto(false, Difficulty.MEDIUM.toString(), 0));
        RankingProfileDto hard = gameSessionHard
                .map(gs -> new RankingProfileDto(true, gs.getDifficulty().toString(), gs.getScore()))
                .orElse(new RankingProfileDto(false, Difficulty.HARD.toString(), 0));
        return new RankingsProfileDto(username,easy, medium, hard);
    }


}
