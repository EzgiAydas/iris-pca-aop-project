package com.odev.irispca.model;

import java.util.List;

public class PcaResult {
    private double[][] originalData;        // Ön işleme öncesi ham veri (150x4)
    private double[][] standardizedData;    // Z-Score standardize edilmiş veri (150x4)
    private double[][] projectedData;       // PCA sonrası 2D veri (150x2)
    private List<String> labels;            // Çiçek türleri (Setosa, Versicolor, Virginica)
    private double[] explainedVarianceRatio;// Her bileşenin açıkladığı varyans oranı (%)

    public PcaResult(double[][] originalData, double[][] standardizedData,
                     double[][] projectedData, List<String> labels,
                     double[] explainedVarianceRatio) {
        this.originalData = originalData;
        this.standardizedData = standardizedData;
        this.projectedData = projectedData;
        this.labels = labels;
        this.explainedVarianceRatio = explainedVarianceRatio;
    }

    public double[][] getOriginalData() { return originalData; }
    public double[][] getStandardizedData() { return standardizedData; }
    public double[][] getProjectedData() { return projectedData; }
    public List<String> getLabels() { return labels; }
    public double[] getExplainedVarianceRatio() { return explainedVarianceRatio; }
}
