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
 * Nguyen-10 benchmark: f(x, y) = 2 sin(x) cos(y), training points U[-1, 1, 100].
 */
public class Nguyen10Problem extends SymbolicRegressionProblem {

    private static final List<Class<? extends Node>> FUNCTIONS = Arrays.asList(
            AddNode.class, SubNode.class, MulNode.class, DivNode.class, SinNode.class, CosNode.class);

    private static final List<Class<? extends Node>> TERMINALS = Arrays.asList(VarNode.class);

    public Nguyen10Problem(List<Target> data) {
        super("Nguyen-10", FUNCTIONS, TERMINALS, data, 3, 8, 8, 200,
                new FeasibilityGPOperator[]{new GPTreeExpansionOperator(), new GPDepthBasedTreePruningOperator()},
                new GPOperator[]{}, new GPRandomProgramSolution());

        VarNode.variables = Arrays.asList("x", "y");
    }

    @Override
    public void evaluate(ProgramSolution solution) {
        super.evaluate(solution);

        // NaN cannot be ordered and breaks population sorting
        if (Double.isNaN(solution.getEval())) {
            solution.setObjective(0, Double.MAX_VALUE);
        }
    }

    public static double targetFunction(double x, double y) {
        return 2 * Math.sin(x) * Math.cos(y);
    }

    /** Points drawn uniformly from [-1, 1] for both variables. */
    public static List<Target> randomPoints(int count, long seed) {
        Random random = new Random(seed);
        List<Target> data = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            double x = -1 + 2 * 1 * random.nextDouble();
            double y = -1 + 2 * 1 * random.nextDouble();
            data.add(point(x, y));
        }
        return data;
    }

    private static Target point(double x, double y) {
        return new Target().when("x", x).when("y", y).targetIs(targetFunction(x, y));
    }
}
