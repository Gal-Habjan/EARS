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
 * Keijzer-15 benchmark: f(x, y) = x^3/5 + y^3/2 - y - x.
 * Training points U[-3, 3, 20], test points E[-3, 3, 0.01].
 */
public class Keijzer15Problem extends SymbolicRegressionProblem {

    private static final List<Class<? extends Node>> FUNCTIONS = Arrays.asList(
            AddNode.class, SubNode.class, MulNode.class, DivNode.class);

    private static final List<Class<? extends Node>> TERMINALS = Arrays.asList(VarNode.class, ConstNode.class);

    public Keijzer15Problem(List<Target> data) {
        super("Keijzer-15", FUNCTIONS, TERMINALS, data, 3, 8, 8, 200,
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
        return Math.pow(x, 3) / 5 + Math.pow(y, 3) / 2 - y - x;
    }

    /** Points drawn uniformly from [-3, 3] for both variables. */
    public static List<Target> randomPoints(int count, long seed) {
        Random random = new Random(seed);
        List<Target> data = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            double x = -3 + 2 * 3 * random.nextDouble();
            double y = -3 + 2 * 3 * random.nextDouble();
            data.add(point(x, y));
        }
        return data;
    }

    /** Test grid E[-3, 3, 0.01] for both variables. */
    public static List<Target> grid() {
        List<Target> data = new ArrayList<>();
        for (int i = -300; i <= 300; i++) {
            for (int j = -300; j <= 300; j++) {
                data.add(point(i / 100.0, j / 100.0));
            }
        }
        return data;
    }

    private static Target point(double x, double y) {
        return new Target().when("x", x).when("y", y).targetIs(targetFunction(x, y));
    }
}
