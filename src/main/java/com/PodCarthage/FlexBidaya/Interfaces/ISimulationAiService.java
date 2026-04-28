package com.PodCarthage.FlexBidaya.Interfaces;

import com.PodCarthage.FlexBidaya.DTO.SimulationAnalyseDTO;
import com.PodCarthage.FlexBidaya.DTO.SimulationAnalyseResponseDTO;

public interface ISimulationAiService {
    SimulationAnalyseResponseDTO analyserSimulation(SimulationAnalyseDTO data);
}