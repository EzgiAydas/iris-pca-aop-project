package com.odev.irispca.service;

import com.odev.irispca.model.PcaResult;
import org.apache.commons.math3.linear.*;
import org.apache.commons.math3.stat.correlation.Covariance;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
public class IrisPcaServiceImpl implements IPcaService {

    @Override
    public List<String[]> loadDataset(String fileName) throws Exception {
        ClassPathResource resource = new ClassPathResource(fileName);
        if (!resource.exists()) {
            throw new IllegalArgumentException("Veri seti bulunamadı: " + fileName);
        }

        List<String[]> rows = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(resource.getInputStream()))) {
            String line;
            boolean isHeader = true;
            while ((line = br.readLine()) != null) {
                if (isHeader) {
                    isHeader = false;
                    continue;
                }
                if (!line.trim().isEmpty()) {
                    rows.add(line.split(","));
                }
            }
        }
        return rows;
    }

    @Override
    public double[][] preprocessData(List<String[]> rawRows) {
        int rowCount = rawRows.size();
        int colCount = 4; // sepal_length, sepal_width, petal_length, petal_width
        double[][] data = new double[rowCount][colCount];

        for (int i = 0; i < rowCount; i++) {
            for (int j = 0; j < colCount; j++) {
                data[i][j] = Double.parseDouble(rawRows.get(i)[j].trim());
            }
        }

        // Z-Score Standardizasyonu: (x - mean) / stdDev
        double[][] standardized = new double[rowCount][colCount];
        for (int j = 0; j < colCount; j++) {
            double sum = 0.0;
            for (int i = 0; i < rowCount; i++) sum += data[i][j];
            double mean = sum / rowCount;

            double sqDiffSum = 0.0;
            for (int i = 0; i < rowCount; i++) sqDiffSum += Math.pow(data[i][j] - mean, 2);
            double stdDev = Math.sqrt(sqDiffSum / (rowCount - 1));

            for (int i = 0; i < rowCount; i++) {
                standardized[i][j] = (data[i][j] - mean) / stdDev;
            }
        }
        return standardized;
    }

    @Override
    public PcaResult applyPca(double[][] standardizedData, double[][] originalData, List<String> labels, int targetComponents) {
        RealMatrix matrix = MatrixUtils.createRealMatrix(standardizedData);

        // 1. Kovaryans Matrisi
        Covariance covariance = new Covariance(matrix);
        RealMatrix covMatrix = covariance.getCovarianceMatrix();

        // 2. Özdeğer (Eigenvalue) ve Özvektör (Eigenvector) Ayrışımı
        EigenDecomposition ed = new EigenDecomposition(covMatrix);
        double[] eigenValues = ed.getRealEigenvalues();

        // Özdeğerleri büyükten küçüğe sıralamak için indeks dizisi oluştur
        Integer[] indices = new Integer[eigenValues.length];
        for (int i = 0; i < eigenValues.length; i++) indices[i] = i;
        Arrays.sort(indices, (a, b) -> Double.compare(eigenValues[b], eigenValues[a]));

        // 3. Açıklanan Varyans Oranları
        double totalVariance = Arrays.stream(eigenValues).sum();
        double[] explainedVarianceRatio = new double[eigenValues.length];
        for (int i = 0; i < eigenValues.length; i++) {
            explainedVarianceRatio[i] = (eigenValues[indices[i]] / totalVariance) * 100.0;
        }

        // 4. En yüksek k özvektörü seçerek projeksiyon matrisi (W) oluştur
        int featureCount = standardizedData[0].length;
        RealMatrix featureVector = MatrixUtils.createRealMatrix(featureCount, targetComponents);
        for (int k = 0; k < targetComponents; k++) {
            RealVector eigenVector = ed.getEigenvector(indices[k]);
            featureVector.setColumnVector(k, eigenVector);
        }

        // 5. Veriyi yeni alt uzaya yansıt (Z = X * W)
        RealMatrix projectedMatrix = matrix.multiply(featureVector);

        return new PcaResult(originalData, standardizedData, projectedMatrix.getData(), labels, explainedVarianceRatio);
    }
}
