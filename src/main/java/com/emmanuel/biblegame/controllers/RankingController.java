package com.emmanuel.biblegame.controllers;

import com.emmanuel.biblegame.dtos.ranking.PageDto;
import com.emmanuel.biblegame.dtos.ranking.RankingDto;
import com.emmanuel.biblegame.dtos.ranking.RankingRequestDto;
import com.emmanuel.biblegame.dtos.ranking.RankingsProfileDto;
import com.emmanuel.biblegame.services.RankingsService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/rankings")
public class RankingController {
    private final RankingsService rankingsService;

    public RankingController(RankingsService rankingsService) {
        this.rankingsService = rankingsService;
    }


    @PostMapping
    public PageDto<RankingDto> getRankingsGlobal(@RequestBody RankingRequestDto rankingRequestDto) {
        return rankingsService.getRanking(rankingRequestDto);
    }

    @GetMapping
    public RankingsProfileDto getRankingsProfile(){
        return rankingsService.getRankingsProfile();
    }
}
