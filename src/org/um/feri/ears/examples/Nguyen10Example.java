package org.um.feri.ears.examples;

import org.um.feri.ears.algorithms.GPAlgorithm;
import org.um.feri.ears.algorithms.gp.ElitismGPAlgorithm;
import org.um.feri.ears.problems.StopCriterion;
import org.um.feri.ears.problems.StopCriterionException;
import org.um.feri.ears.problems.Task;
import org.um.feri.ears.problems.gp.Nguyen10Problem;
import org.um.feri.ears.problems.gp.ProgramProblem;
import org.um.feri.ears.problems.gp.ProgramSolution;

public class Nguyen10Example {

    public static void main(String[] args) {
        Nguyen10Problem train = new Nguyen10Problem(Nguyen10Problem.randomPoints(100, 1));
        Nguyen10Problem test = new Nguyen10Problem(Nguyen10Problem.randomPoints(100, 2));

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
