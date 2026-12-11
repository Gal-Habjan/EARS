package org.um.feri.ears.examples.eco;

import org.um.feri.ears.algorithms.NumberAlgorithm;
import org.um.feri.ears.algorithms.so.eco.ECO;
import org.um.feri.ears.problems.*;
import org.um.feri.ears.problems.unconstrained.Sphere;

/**
 * Quick single run of ECO on Sphere. isDebug = true prints every improvement.
 */
public class ECOSingleRun {

    public static void main(String[] args) {
        DoubleProblem problem = new Sphere(5);
        Task<NumberSolution<Double>, DoubleProblem> task =
                new Task<>(problem, StopCriterion.EVALUATIONS, 10000, 0, 0);

        NumberAlgorithm alg = new ECO(30, true);
        try {
            NumberSolution<Double> best = alg.execute(task);
            System.out.println("Best solution found = " + best);
        } catch (StopCriterionException e) {
            e.printStackTrace();
        }
    }
}
