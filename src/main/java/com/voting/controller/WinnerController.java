package com.voting.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.voting.entity.Winner;
import com.voting.service.WinnerService;

@RestController
@RequestMapping("/api")
public class WinnerController {

    @Autowired
    private WinnerService winnerService;

    @PostMapping("/winner")
    public Winner announceWinner(@RequestBody Winner winner){

        return winnerService.saveWinner(winner);

    }

    @GetMapping("/winner")
    public Winner getWinner(){

        return winnerService.getWinner();

    }

}