package com.PodCarthage.FlexBidaya.Controller;


import com.PodCarthage.FlexBidaya.Entity.Expert;
import com.PodCarthage.FlexBidaya.Interfaces.IExpertService;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/experts")
@RequiredArgsConstructor
public class ExpertController {

    private final IExpertService expertService;

    @PostMapping
    public Expert createExpert(@RequestBody Expert expert) {
        return expertService.saveExpert(expert);
    }

    @GetMapping
    public List<Expert> getAllExperts() {
        return expertService.getAllExperts();
    }

    @GetMapping("/{id}")
    public Expert getExpertById(@PathVariable Long id) {
        return expertService.getExpertById(id);
    }

    @DeleteMapping("/{id}")
    public void deleteExpert(@PathVariable Long id) {
        expertService.deleteExpert(id);
    }
}