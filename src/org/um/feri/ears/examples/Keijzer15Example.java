package org.um.feri.ears.examples;

import org.um.feri.ears.algorithms.GPAlgorithm;
import org.um.feri.ears.algorithms.gp.ElitismGPAlgorithm;
import org.um.feri.ears.problems.StopCriterion;
import org.um.feri.ears.problems.StopCriterionException;
import org.um.feri.ears.problems.Task;
import org.um.feri.ears.problems.gp.Keijzer15Problem;
import org.um.feri.ears.problems.gp.ProgramProblem;
import org.um.feri.ears.problems.gp.ProgramSolution;

public class Keijzer15Example {

    public static void main(String[] args) {
        Keijzer15Problem train = new Keijzer15Problem(Keijzer15Problem.randomPoints(20, 1));
        Keijzer15Problem test = new Keijzer15Problem(Keijzer15Problem.grid());

        Task<ProgramSolution, ProgramProblem> task =
                new Task<>(train, StopCriterion.EVALUATIONS, 50000, 0, 0);
        GPAlgorithm algorithm = new ElitismGPAlgorithm();

        try {
            ProgramSolution best = algorithm.execute(task);
            System.out.println("Equation: " + best);
            System.out.println("Train MSE: " + best.getEval());
            test.evaluate(best);
            System.out.println("Test MSE: " + best.getEval());
        } catch (StopCriterionException e) {
            e.printStackTrace();
        }
    }
}
