package ru.itmo.tpo.lab2.util;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;
import ru.itmo.tpo.lab2.function.AbstractFunction;

import java.awt.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;

public class PNGGraphWriter {
    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;

    private final AbstractFunction function;
    private final String title;
    private final Path filePath;

    public PNGGraphWriter(AbstractFunction function, String outputDir, String fileName) throws IOException {
        this.function = function;
        this.title = fileName;
        this.filePath = Path.of(outputDir, fileName + ".png");
        Files.createDirectories(this.filePath.getParent());
    }

    public void write(BigDecimal x1, BigDecimal x2, BigDecimal step, BigDecimal precision, double maxAbsY) throws IOException {
        XYSeriesCollection dataset = new XYSeriesCollection();
        dataset.addSeries(calculateSeries(x1, x2, step, precision, maxAbsY));

        JFreeChart chart = ChartFactory.createXYLineChart(
                title,
                "X",
                "Y",
                dataset,
                PlotOrientation.VERTICAL,
                false,
                false,
                false
        );
        chart.setBackgroundPaint(new Color(252, 252, 252));

        XYPlot plot = chart.getXYPlot();
        plot.setBackgroundPaint(new Color(248, 248, 248));
        plot.setDomainGridlinePaint(new Color(220, 220, 220));
        plot.setRangeGridlinePaint(new Color(220, 220, 220));

        NumberAxis rangeAxis = (NumberAxis) plot.getRangeAxis();
        rangeAxis.setAutoRange(false);
        rangeAxis.setRange(-maxAbsY, maxAbsY);

        ChartUtils.saveChartAsPNG(filePath.toFile(), chart, WIDTH, HEIGHT);
    }

    private XYSeries calculateSeries(BigDecimal x1, BigDecimal x2, BigDecimal step, BigDecimal precision, double maxAbsY) {
        XYSeries series = new XYSeries(title);

        for (BigDecimal current = x1; current.compareTo(x2) <= 0; current = current.add(step)) {
            try {
                BigDecimal y = function.calculate(current, precision);
                series.add(current.doubleValue(), y.doubleValue());
            } catch (ArithmeticException ignored) {
            }
        }

        return series;
    }
}
