package org.um.feri.ears.examples.eco;

import org.um.feri.ears.algorithms.so.eco.ECO;
import org.um.feri.ears.problems.*;
import org.um.feri.ears.problems.unconstrained.Sphere;
import org.um.feri.ears.util.random.RNG;

/**
 * Comparison with the original source code: same random numbers, same problem,
 * print the population every generation (at least 100 generations) and diff the
 * output against the original implementation.
 */
public class ECOCompare {

    public static void main(String[] args) {
        // Same random numbers as MATLAB: rng(42, 'twister') with randn.m next to ECO.m
        RNG.setSelectedRandomGenerator(RNG.RngType.MATLAB_MT);
        RNG.setSeed(42);

        int popSize = 30;
        int generations = 100;
        int dim = 5;

        DoubleProblem problem = new Sphere(dim); // TODO: same problem as in original code run
        Task<NumberSolution<Double>, DoubleProblem> task =
                new Task<>(problem, StopCriterion.ITERATIONS, 0, 0, generations);

        ECO.printPopulation = true;
        ECO alg = new ECO(popSize);
        try {
            NumberSolution<Double> best = alg.execute(task);
            System.out.println("Best solution found = " + best);
        } catch (StopCriterionException e) {
            e.printStackTrace();
        }
    }
}
