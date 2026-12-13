package org.um.feri.ears.problems.gp;

import org.um.feri.ears.individual.generations.gp.GPRandomProgramSolution;
import org.um.feri.ears.individual.representations.gp.Node;
import org.um.feri.ears.individual.representations.gp.Target;
import org.um.feri.ears.individual.representations.gp.symbolic.regression.*;
import org.um.feri.ears.operators.gp.FeasibilityGPOperator;
import org.um.feri.ears.operators.gp.GPDepthBasedTreePruningOperator;
import org.um.feri.ears.operators.gp.GPOperator;
import org.um.feri.ears.operators.gp.GPTreeExpansionOperator;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * Koza-3 symbolic regression benchmark: f(x) = x^6 - 2x^4 + x^2, x in [-1, 1].
 * Fitness is the mean squared error over the sampled points.
 */
public class Koza3Problem extends SymbolicRegressionProblem {

    private static final List<Class<? extends Node>> FUNCTIONS = Arrays.asList(
            AddNode.class, SubNode.class, MulNode.class, DivNode.class);

    private static final List<Class<? extends Node>> TERMINALS = Arrays.asList(VarNode.class);

    /**
     * @param points number of x values drawn uniformly from [-1, 1]
     * @param seed   seed for drawing the points, so a data set can be repeated
     */
    public Koza3Problem(int points, long seed) {
        super("Koza-3", FUNCTIONS, TERMINALS, sample(points, seed), 3, 8, 8, 200,
                new FeasibilityGPOperator[]{new GPTreeExpansionOperator(), new GPDepthBasedTreePruningOperator()},
                new GPOperator[]{}, new GPRandomProgramSolution());

        VarNode.variables = Arrays.asList("x");
    }

    @Override
    public void evaluate(ProgramSolution solution) {
        super.evaluate(solution);

        // PowNode can produce NaN, which cannot be ordered and breaks population sorting
        if (Double.isNaN(solution.getEval())) {
            solution.setObjective(0, Double.MAX_VALUE);
        }
    }

    public static double targetFunction(double x) {
        return Math.pow(x, 6) - 2 * Math.pow(x, 4) + Math.pow(x, 2);
    }

    private static List<Target> sample(int points, long seed) {
        Random random = new Random(seed);
        List<Target> data = new ArrayList<>();
        for (int i = 0; i < points; i++) {
            double x = -1 + 2 * random.nextDouble();
            data.add(new Target().when("x", x).targetIs(targetFunction(x)));
        }
        return data;
    }
}
