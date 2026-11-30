package com.odev.irispca.visualization;

import com.odev.irispca.model.PcaResult;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYItemRenderer;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;
import org.springframework.stereotype.Component;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class PcaVisualization {

    public void visualizeAll(PcaResult result) throws IOException {
        File resultsDir = new File("results");
        if (!resultsDir.exists()) {
            resultsDir.mkdirs();
        }

        JFreeChart beforeChart = createScatterChart(
                result.getOriginalData(), result.getLabels(),
                "PCA Öncesi Veri Dağılımı (Sepal Length vs Sepal Width)",
                "Sepal Length (cm)", "Sepal Width (cm)"
        );

        JFreeChart afterChart = createScatterChart(
                result.getProjectedData(), result.getLabels(),
                "PCA Sonrası 2D Dağılım Grafiği (PC1 vs PC2)",
                String.format("PC1 (%.2f%% Varyans)", result.getExplainedVarianceRatio()[0]),
                String.format("PC2 (%.2f%% Varyans)", result.getExplainedVarianceRatio()[1])
        );

        JFreeChart varianceChart = createVarianceBarChart(result.getExplainedVarianceRatio());

        // Grafikleri results klasörüne PNG olarak kaydet
        ChartUtils.saveChartAsPNG(new File("results/1_pca_oncesi.png"), beforeChart, 800, 600);
        ChartUtils.saveChartAsPNG(new File("results/2_pca_sonrasi_2d.png"), afterChart, 800, 600);
        ChartUtils.saveChartAsPNG(new File("results/3_aciklanan_varyans.png"), varianceChart, 800, 600);

        // Tek bir pencerede 3 grafiği yan yana göster
        displayChartsInFrame(beforeChart, afterChart, varianceChart);
    }

    private JFreeChart createScatterChart(double[][] data, List<String> labels, String title, String xLabel, String yLabel) {
        Map<String, XYSeries> seriesMap = new HashMap<>();
        for (int i = 0; i < data.length; i++) {
            String species = labels.get(i);
            seriesMap.computeIfAbsent(species, XYSeries::new).add(data[i][0], data[i][1]);
        }

        XYSeriesCollection dataset = new XYSeriesCollection();
        seriesMap.values().forEach(dataset::addSeries);

        JFreeChart chart = ChartFactory.createScatterPlot(
                title, xLabel, yLabel, dataset,
                PlotOrientation.VERTICAL, true, true, false
        );

        XYPlot plot = chart.getXYPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setDomainGridlinePaint(Color.LIGHT_GRAY);
        plot.setRangeGridlinePaint(Color.LIGHT_GRAY);

        XYItemRenderer renderer = plot.getRenderer();
        renderer.setSeriesPaint(0, new Color(231, 76, 60));   // Kırmızı
        renderer.setSeriesPaint(1, new Color(46, 204, 113));  // Yeşil
        renderer.setSeriesPaint(2, new Color(52, 152, 219));  // Mavi

        return chart;
    }

    private JFreeChart createVarianceBarChart(double[] varianceRatios) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (int i = 0; i < varianceRatios.length; i++) {
            dataset.addValue(varianceRatios[i], "Açıklanan Varyans (%)", "PC" + (i + 1));
        }

        return ChartFactory.createBarChart(
                "Temel Bileşenlerin Açıkladığı Varyans Oranları",
                "Temel Bileşenler (Principal Components)",
                "Varyans Oranı (%)",
                dataset,
                PlotOrientation.VERTICAL,
                false, true, false
        );
    }

    private void displayChartsInFrame(JFreeChart c1, JFreeChart c2, JFreeChart c3) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Iris PCA & AOP Analiz Sonuçları");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLayout(new GridLayout(1, 3));

            frame.add(new ChartPanel(c1));
            frame.add(new ChartPanel(c2));
            frame.add(new ChartPanel(c3));

            frame.setSize(1500, 500);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
