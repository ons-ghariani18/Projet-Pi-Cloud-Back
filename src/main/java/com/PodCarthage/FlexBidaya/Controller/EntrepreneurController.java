package com.PodCarthage.FlexBidaya.Controller;


import com.PodCarthage.FlexBidaya.Entity.Entrepreneur;
import com.PodCarthage.FlexBidaya.Interfaces.IEntrepreneurService;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/entrepreneurs")
@RequiredArgsConstructor
public class EntrepreneurController {

    private final IEntrepreneurService entrepreneurService;

    @PostMapping
    public Entrepreneur createEntrepreneur(@RequestBody Entrepreneur entrepreneur) {
        return entrepreneurService.saveEntrepreneur(entrepreneur);
    }

    @GetMapping
    public List<Entrepreneur> getAllEntrepreneurs() {
        return entrepreneurService.getAllEntrepreneurs();
    }

    @GetMapping("/{id}")
    public Entrepreneur getEntrepreneurById(@PathVariable Long id) {
        return entrepreneurService.getEntrepreneurById(id);
    }

    @DeleteMapping("/{id}")
    public void deleteEntrepreneur(@PathVariable Long id) {
        entrepreneurService.deleteEntrepreneur(id);
    }
}