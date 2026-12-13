package org.um.feri.ears.examples;

import org.um.feri.ears.algorithms.gp.ElitismGPAlgorithm;
import org.um.feri.ears.problems.StopCriterion;
import org.um.feri.ears.problems.StopCriterionException;
import org.um.feri.ears.problems.Task;
import org.um.feri.ears.problems.gp.EnergyProblem;
import org.um.feri.ears.problems.gp.ProgramProblem;
import org.um.feri.ears.problems.gp.ProgramSolution;

import java.io.IOException;
import java.nio.file.Path;

public class EnergyExample {

    private static final int RUNS = 5;
    private static final int EVALUATIONS = 50000;

    public static void main(String[] args) throws IOException, StopCriterionException {
        solve("Heating load", EnergyProblem.HEATING);
        solve("Cooling load", EnergyProblem.COOLING);


    }

    private static void solve(String name, int targetColumn) throws IOException, StopCriterionException {
        System.out.println("=== " + name + " ===");
        // The same seed gives both targets the same train and test rows
        EnergyProblem.Data data = EnergyProblem.load(Path.of("test_data/energy_pripravljeni.csv"), targetColumn, 1);
        EnergyProblem train = new EnergyProblem(data.train);
        EnergyProblem test = new EnergyProblem(data.test);

        ProgramSolution best = null;
        for (int run = 1; run <= RUNS; run++) {
            Task<ProgramSolution, ProgramProblem> task =
                    new Task<>(train, StopCriterion.EVALUATIONS, EVALUATIONS, 0, 0);
            ProgramSolution solution = new ElitismGPAlgorithm().execute(task);
            System.out.println("Run " + run + " train RMSE: " + rmse(solution, data));

            // The best run is chosen on training data only
            if (best == null || solution.getEval() < best.getEval()) {
                best = solution;
            }
        }

        System.out.println("Equation (standardised variables): " + best);
        System.out.println("Train RMSE: " + rmse(best, data));
        test.evaluate(best);
        System.out.println("Test RMSE: " + rmse(best, data));
    }

    /** Root mean squared error in the units of the original target. */
    private static double rmse(ProgramSolution solution, EnergyProblem.Data data) {
        return Math.sqrt(solution.getEval()) * data.targetDeviation;
    }
}
