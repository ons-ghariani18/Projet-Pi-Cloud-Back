package com.PodCarthage.FlexBidaya.Services;


import com.PodCarthage.FlexBidaya.Entity.Expert;
import com.PodCarthage.FlexBidaya.Interfaces.IExpertService;
import com.PodCarthage.FlexBidaya.Repository.ExpertRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ExpertServiceImpl implements IExpertService {

    private final ExpertRepository expertRepository;

    @Override
    public Expert saveExpert(Expert expert) {
        return expertRepository.save(expert);
    }

    @Override
    public List<Expert> getAllExperts() {
        return expertRepository.findAll();
    }

    @Override
    public Expert getExpertById(Long id) {
        return expertRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Expert not found"));
    }

    @Override
    public void deleteExpert(Long id) {
        expertRepository.deleteById(id);
    }
}