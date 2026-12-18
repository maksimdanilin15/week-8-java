package com.example.dsdnguy;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class dsdnguy {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BenchResult {
        private int n;
        private long fibValue;
        private double recursiveMs;
        private double memoMs;
    }

    public static void main(String[] args) throws Exception {
        System.out.println("\nrecursive_ms;memo_ms");
        List<BenchResult> results = new ArrayList<>();

        for (int n = 25; n <= 40; n += 3) {
            long t1 = System.nanoTime();
            long f1 = fibRecursive(n);
            long t2 = System.nanoTime();

            long m1 = System.nanoTime();
            long f2 = fibMemo(n);
            long m2 = System.nanoTime();

            double recMs = (t2 - t1) / 1_000_000.0;
            double memMs = (m2 - m1) / 1_000_000.0;
            System.out.printf("%d;%.4f;%.4f%n", n, recMs, memMs);

            results.add(new BenchResult(n, f2, recMs, memMs));
        }

        ObjectMapper mapper = new ObjectMapper();
        String json = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(results);
        System.out.println("\nJSON результатов:\n" + json);
        mapper.writeValue(new File("fib_results.json"), results);

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (BenchResult r : results) {
            dataset.addValue(r.getRecursiveMs(), "recursive", String.valueOf(r.getN()));
            dataset.addValue(r.getMemoMs(), "memo", String.valueOf(r.getN()));
        }

        JFreeChart chart = ChartFactory.createBarChart(
                "Fibonacci: время выполнения (мс)",
                "n",
                "Время, мс",
                dataset
        );

        File out = new File("fibonacci-chart.png");
        ChartUtils.saveChartAsPNG(out, chart, 800, 500);
        System.out.println("График сохранён: " + out.getAbsolutePath());
    }

    public static long fibRecursive(int n) {
        if (n <= 1) return n;
        return fibRecursive(n - 1) + fibRecursive(n - 2);
    }

    public static long fibMemo(int n) {
        long[] memo = new long[n + 1];
        Arrays.fill(memo, -1);
        return fibMemoHelper(n, memo);
    }

    private static long fibMemoHelper(int n, long[] memo) {
        if (n <= 1) return n;
        if (memo[n] != -1) return memo[n];
        memo[n] = fibMemoHelper(n - 1, memo) + fibMemoHelper(n - 2, memo);
        return memo[n];
    }
}