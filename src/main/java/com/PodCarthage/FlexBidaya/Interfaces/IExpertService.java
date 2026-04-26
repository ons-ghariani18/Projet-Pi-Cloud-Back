package com.PodCarthage.FlexBidaya.Interfaces;

import com.PodCarthage.FlexBidaya.Entity.Expert;
import java.util.List;

public interface IExpertService {
    Expert saveExpert(Expert expert);
    List<Expert> getAllExperts();
    Expert getExpertById(Long id);
    void deleteExpert(Long id);
}