package org.um.feri.ears.problems.gp;

import org.um.feri.ears.individual.generations.gp.GPRandomProgramSolution;
import org.um.feri.ears.individual.representations.gp.Node;
import org.um.feri.ears.individual.representations.gp.Target;
import org.um.feri.ears.individual.representations.gp.symbolic.regression.*;
import org.um.feri.ears.operators.gp.FeasibilityGPOperator;
import org.um.feri.ears.operators.gp.GPDepthBasedTreePruningOperator;
import org.um.feri.ears.operators.gp.GPOperator;
import org.um.feri.ears.operators.gp.GPTreeExpansionOperator;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Prediction of building heating or cooling load (UCI Energy Efficiency, Tsanas and Xifara 2012).
 * Inputs and target are standardised with the mean and deviation of the training rows.
 */
public class EnergyProblem extends SymbolicRegressionProblem {

    private static final int INPUTS = 8;

    // Target columns; outcome columns are never used as inputs
    public static final int HEATING = 8; // toplotna_obremenitev
    public static final int COOLING = 9; // hladilna_obremenitev

    private static final List<Class<? extends Node>> FUNCTIONS = Arrays.asList(
            AddNode.class, SubNode.class, MulNode.class, DivNode.class, SqrtNode.class);

    private static final List<Class<? extends Node>> TERMINALS = Arrays.asList(VarNode.class, ConstNode.class);

    /** Train and test rows, plus the deviation needed to convert errors back to original units. */
    public static class Data {
        public final List<Target> train = new ArrayList<>();
        public final List<Target> test = new ArrayList<>();
        public double targetDeviation;
    }

    public EnergyProblem(List<Target> rows) {
        super("EnergyLoad", FUNCTIONS, TERMINALS, rows, 3, 8, 8, 200,
                new FeasibilityGPOperator[]{new GPTreeExpansionOperator(), new GPDepthBasedTreePruningOperator()},
                new GPOperator[]{}, new GPRandomProgramSolution());
    }

    @Override
    public void evaluate(ProgramSolution solution) {
        super.evaluate(solution);

        // NaN cannot be ordered and breaks population sorting
        if (Double.isNaN(solution.getEval())) {
            solution.setObjective(0, Double.MAX_VALUE);
        }
    }

    /** Reads the CSV, shuffles the rows, splits them 80/20 and sets the GP variables. */
    public static Data load(Path csv, int targetColumn, long seed) throws IOException {
        List<String> lines = Files.readAllLines(csv);
        String[] header = lines.get(0).split(",");

        List<double[]> rows = new ArrayList<>();
        for (String line : lines.subList(1, lines.size())) {
            String[] cells = line.split(",");
            double[] row = new double[INPUTS + 1]; // inputs, then the chosen target
            for (int c = 0; c < INPUTS; c++) {
                row[c] = Double.parseDouble(cells[c]);
            }
            row[INPUTS] = Double.parseDouble(cells[targetColumn]);
            rows.add(row);
        }
        Collections.shuffle(rows, new Random(seed));
        int trainSize = (int) Math.round(rows.size() * 0.8);

        double[] mean = new double[INPUTS + 1];
        double[] deviation = new double[INPUTS + 1];
        for (int c = 0; c <= INPUTS; c++) {
            for (int r = 0; r < trainSize; r++) {
                mean[c] += rows.get(r)[c] / trainSize;
            }
            for (int r = 0; r < trainSize; r++) {
                deviation[c] += Math.pow(rows.get(r)[c] - mean[c], 2) / trainSize;
            }
            deviation[c] = Math.sqrt(deviation[c]);
        }

        Data data = new Data();
        data.targetDeviation = deviation[INPUTS];
        for (int r = 0; r < rows.size(); r++) {
            Target target = new Target();
            for (int c = 0; c < INPUTS; c++) {
                target.when(header[c], (rows.get(r)[c] - mean[c]) / deviation[c]);
            }
            target.targetIs((rows.get(r)[INPUTS] - mean[INPUTS]) / deviation[INPUTS]);
            (r < trainSize ? data.train : data.test).add(target);
        }

        VarNode.variables = Arrays.asList(Arrays.copyOf(header, INPUTS));
        return data;
    }
}
