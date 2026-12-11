package org.um.feri.ears.examples.eco;

import org.um.feri.ears.algorithms.NumberAlgorithm;
import org.um.feri.ears.algorithms.so.eco.ECO;
import org.um.feri.ears.algorithms.so.gwo.GWO;
import org.um.feri.ears.algorithms.so.mvo.MVO;
import org.um.feri.ears.algorithms.so.ssa.SSA;
import org.um.feri.ears.algorithms.so.woa.WOA;
import org.um.feri.ears.benchmark.AlgorithmRunResult;
import org.um.feri.ears.benchmark.Benchmark;
import org.um.feri.ears.problems.DoubleProblem;
import org.um.feri.ears.problems.NumberSolution;
import org.um.feri.ears.problems.StopCriterionException;
import org.um.feri.ears.problems.Task;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ECOPaperBenchmarkRun {

    private static final int RUNS = 30;
    private static final int POP_SIZE = 40;

    public static void main(String[] args) {
        Benchmark.printInfo = false;

        Map<String, Map<String, List<Double>>> values = new LinkedHashMap<>();

        ECOPaperBenchmark benchmark = new ECOPaperBenchmark() {
            @Override
            @SuppressWarnings({"unchecked", "rawtypes"})
            protected ArrayList runOneTask(Task task) {
                ArrayList results = super.runOneTask(task);
                for (Object o : results) {
                    AlgorithmRunResult r = (AlgorithmRunResult) o;
                    values.computeIfAbsent(task.getProblemName(), k -> new LinkedHashMap<>())
                            .computeIfAbsent(r.algorithm.getId(), k -> new ArrayList<>())
                            .add(r.solution.getEval());
                }
                return results;
            }
        };

        ArrayList<NumberAlgorithm> algorithms = new ArrayList<>();
        algorithms.add(new ECO(POP_SIZE));
        algorithms.add(new GWO(POP_SIZE));
        algorithms.add(new FreshWOA());
        algorithms.add(new SSA(POP_SIZE));
        algorithms.add(new MVO(POP_SIZE));

        benchmark.addAlgorithms(algorithms);
        benchmark.run(RUNS);

        printTable(values);
    }

    private static class FreshWOA extends WOA {
        FreshWOA() {
            super(POP_SIZE);
        }

        @Override
        public NumberSolution<Double> execute(Task<NumberSolution<Double>, DoubleProblem> task) throws StopCriterionException {
            return new WOA(POP_SIZE).execute(task);
        }
    }

    private static void printTable(Map<String, Map<String, List<Double>>> values) {
        System.out.println("problem,algorithm,mean,std,best");
        values.forEach((problem, byAlgorithm) -> byAlgorithm.forEach((algorithm, fitness) -> {
            double mean = fitness.stream().mapToDouble(Double::doubleValue).average().orElse(Double.NaN);
            double variance = fitness.stream().mapToDouble(v -> (v - mean) * (v - mean)).sum() / (fitness.size() - 1);
            double best = fitness.stream().mapToDouble(Double::doubleValue).min().orElse(Double.NaN);
            System.out.printf(Locale.ROOT, "%s,%s,%.4e,%.4e,%.4e%n", problem, algorithm, mean, Math.sqrt(variance), best);
        }));
    }
}
