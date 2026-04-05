package ru.itmo.tpo.lab2;

import ru.itmo.tpo.lab2.function.AbstractFunction;
import ru.itmo.tpo.lab2.log.BaseNLogarithm;
import ru.itmo.tpo.lab2.log.NaturalLogarithm;
import ru.itmo.tpo.lab2.trig.*;
import ru.itmo.tpo.lab2.util.CSVGraphWriter;
import ru.itmo.tpo.lab2.util.PNGGraphWriter;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

import static java.math.RoundingMode.HALF_EVEN;

public class Main {
    private static final BigDecimal PRECISION = new BigDecimal("0.0000001");
    private static final BigDecimal START = new BigDecimal("-10.0").setScale(7, HALF_EVEN);
    private static final BigDecimal END = new BigDecimal("10.0").setScale(7, HALF_EVEN);
    private static final BigDecimal STEP = new BigDecimal("0.01");
    private static final String OUTPUT_DIR = System.getProperty("user.dir") + File.separator + "plots" + File.separator;

    public static void main(String[] args) {
        try {
            generateFunctionData();
        } catch (IOException exception) {
            System.err.println("Ошибка при работе с файлами: " + exception.getMessage());
        }
    }

    static void generateFunctionData() throws IOException {
        Sine sine = new Sine();
        Cosine cosine = new Cosine(sine);
        Secant secant = new Secant(cosine);
        Cosecant cosecant = new Cosecant(sine);
        Cotangent cotangent = new Cotangent(sine, cosine);
        NaturalLogarithm naturalLogarithm = new NaturalLogarithm();
        BaseNLogarithm log2 = new BaseNLogarithm(2, naturalLogarithm);
        BaseNLogarithm log3 = new BaseNLogarithm(3, naturalLogarithm);
        EquationSystem equationSystem = new EquationSystem(sine, secant, cosecant, cotangent, naturalLogarithm, log2, log3);

        Map<String, AbstractFunction> functions = new LinkedHashMap<>();
        functions.put("Sine", sine);
        functions.put("Cosine", cosine);
        functions.put("Secant", secant);
        functions.put("Cosecant", cosecant);
        functions.put("Cotangent", cotangent);
        functions.put("NaturalLogarithm", naturalLogarithm);
        functions.put("BaseNLogarithm_2", log2);
        functions.put("BaseNLogarithm_3", log3);
        functions.put("EquationSystem", equationSystem);

        for (Map.Entry<String, AbstractFunction> entry : functions.entrySet()) {
            new CSVGraphWriter(entry.getValue(), OUTPUT_DIR, entry.getKey()).write(START, END, STEP, PRECISION);
            double maxAbsY = switch (entry.getKey()) {
                case "Sine", "Cosine" -> 2.0;
                default -> 10.0;
            };
            new PNGGraphWriter(entry.getValue(), OUTPUT_DIR, entry.getKey()).write(START, END, STEP, PRECISION, maxAbsY);
        }
    }
}
