package ru.itmo.tpo.lab2.util;

import ru.itmo.tpo.lab2.function.AbstractFunction;

import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

public class CSVGraphWriter {
    private final AbstractFunction function;
    private final Path filePath;

    public CSVGraphWriter(AbstractFunction function, String outputDir, String fileName) throws IOException {
        this.function = function;
        this.filePath = Path.of(outputDir, fileName + ".csv");
        Files.createDirectories(this.filePath.getParent());
    }

    public void write(BigDecimal x1, BigDecimal x2, BigDecimal step, BigDecimal precision) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(filePath)) {
            writer.write("x,y");
            writer.newLine();
            for (BigDecimal current = x1; current.compareTo(x2) <= 0; current = current.add(step)) {
                try {
                    BigDecimal y = function.calculate(current, precision);
                    writer.write(String.format(Locale.ENGLISH, "%f,%f%n", current.doubleValue(), y.doubleValue()));
                } catch (ArithmeticException exception) {
                    writer.newLine();
                }
            }
        }
    }
}
