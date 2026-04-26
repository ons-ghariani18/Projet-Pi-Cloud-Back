package com.PodCarthage.FlexBidaya.Services;


import com.PodCarthage.FlexBidaya.Entity.Entrepreneur;
import com.PodCarthage.FlexBidaya.Interfaces.IEntrepreneurService;
import com.PodCarthage.FlexBidaya.Repository.EntrepreneurRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EntrepreneurServiceImpl implements IEntrepreneurService {

    private final EntrepreneurRepository entrepreneurRepository;

    @Override
    public Entrepreneur saveEntrepreneur(Entrepreneur entrepreneur) {
        return entrepreneurRepository.save(entrepreneur);
    }

    @Override
    public List<Entrepreneur> getAllEntrepreneurs() {
        return entrepreneurRepository.findAll();
    }

    @Override
    public Entrepreneur getEntrepreneurById(Long id) {
        return entrepreneurRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Entrepreneur not found"));
    }

    @Override
    public void deleteEntrepreneur(Long id) {
        entrepreneurRepository.deleteById(id);
    }
}