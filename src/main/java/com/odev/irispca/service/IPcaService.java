package com.odev.irispca.service;

import com.odev.irispca.model.PcaResult;
import java.util.List;

public interface IPcaService {
    List<String[]> loadDataset(String fileName) throws Exception;
    double[][] preprocessData(List<String[]> rawRows);
    PcaResult applyPca(double[][] standardizedData, double[][] originalData, List<String> labels, int targetComponents);
}
