package com.PodCarthage.FlexBidaya.Interfaces;


import com.PodCarthage.FlexBidaya.Entity.Entrepreneur;
import java.util.List;

public interface IEntrepreneurService {
    Entrepreneur saveEntrepreneur(Entrepreneur entrepreneur);
    List<Entrepreneur> getAllEntrepreneurs();
    Entrepreneur getEntrepreneurById(Long id);
    void deleteEntrepreneur(Long id);
}