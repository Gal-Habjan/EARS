package org.um.feri.ears.examples.eco;

import org.um.feri.ears.algorithms.NumberAlgorithm;
import org.um.feri.ears.algorithms.so.eco.ECO;
import org.um.feri.ears.benchmark.SOBenchmark;
import org.um.feri.ears.problems.*;
import org.um.feri.ears.util.random.RNG;

import java.util.List;
import java.util.Locale;

public class ECOPaperBenchmark extends SOBenchmark<NumberSolution<Double>, NumberSolution<Double>, DoubleProblem, NumberAlgorithm> {

    public ECOPaperBenchmark() {
        super();
        name = "ECO paper benchmark";
        shortName = "ECOPaper";
        maxIterations = 0;
        dimension = 30;
        maxEvaluations = 40 + 500 * 40;
    }

    public static void main(String[] args) throws StopCriterionException {
        int runs = args.length > 0 ? Integer.parseInt(args[0]) : 30;
        int only = args.length > 1 ? Integer.parseInt(args[1]) : 0;
        RNG.setSelectedRandomGenerator(RNG.RngType.MATLAB_MT);
        int popSize = 40;
        int iterations = 500;

        if (only == 0) {
            System.out.println("problem,mean,std,best");
        }
        List<DoubleProblem> problems = ECOPaperProblems.all();
        for (int index = 1; index <= problems.size(); index++) {
            if (only != 0 && index != only) {
                continue;
            }
            DoubleProblem problem = problems.get(index - 1);
            double[] fitness = new double[runs];
            double mean = 0;
            double best = Double.POSITIVE_INFINITY;
            for (int run = 0; run < runs; run++) {
                RNG.setSeed(42 + run);
                Task<NumberSolution<Double>, DoubleProblem> task =
                        new Task<>(problem, StopCriterion.ITERATIONS, 0, 0, iterations);
                fitness[run] = new ECO(popSize).execute(task).getEval();
                mean += fitness[run] / runs;
                best = Math.min(best, fitness[run]);
                if (only != 0) {
                    System.out.println("RUN," + index + "," + run + "," + fitness[run]);
                }
            }
            if (only == 0) {
                double variance = 0;
                for (double value : fitness) {
                    variance += (value - mean) * (value - mean) / (runs - 1);
                }
                System.out.printf(Locale.ROOT, "%s,%.4e,%.4e,%.4e%n", problem.getName(), mean, Math.sqrt(variance), best);
            }
        }
    }

    @Override
    protected void addTask(DoubleProblem problem, StopCriterion stopCriterion, int maxEvaluations, long time, int maxIterations) {
        tasks.add(new Task<>(problem, stopCriterion, maxEvaluations, time, maxIterations));
    }

    @Override
    public void initAllProblems() {
        for (DoubleProblem problem : ECOPaperProblems.all()) {
            addTask(problem, stopCriterion, maxEvaluations, 0, maxIterations);
        }
    }
}
