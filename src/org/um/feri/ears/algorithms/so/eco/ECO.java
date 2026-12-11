package org.um.feri.ears.algorithms.so.eco;

import org.apache.commons.math3.special.Gamma;
import org.um.feri.ears.algorithms.AlgorithmInfo;
import org.um.feri.ears.algorithms.Author;
import org.um.feri.ears.algorithms.NumberAlgorithm;
import org.um.feri.ears.problems.*;
import org.um.feri.ears.util.ManhattanDistance;
import org.um.feri.ears.util.Util;
import org.um.feri.ears.util.annotation.AlgorithmParameter;
import org.um.feri.ears.util.comparator.ProblemComparator;
import org.um.feri.ears.util.random.RNG;

import java.util.ArrayList;

/**
 * ECO - Educational Competition Optimizer (Lian et al., 2024).
 * Source code: https://github.com/junbolian/ECO
 * <p>
 * Three stages cycled by iteration (mod 3): primary school (Eq. 3-4),
 * middle school (Eq. 10-11), high school (Eq. 12-13). Initialization with
 * logistic chaos map (Eq. 1-2).
 * <p>
 * DEVELOPMENT VERSION. Before submitting the cleaned version remove everything
 * marked with "DEV" (printPopulation, printPopulation()).
 */
public class ECO extends NumberAlgorithm {

    @AlgorithmParameter(name = "population size")
    private int popSize; // paper: best performance with N = 40

    @AlgorithmParameter(name = "threshold H (gifted students)")
    private double giftedThreshold = 0.5;


    @AlgorithmParameter(name = "schools ratio in primary stage (G1)")
    private double primarySchoolRatio = 0.2; // top 20% are schools

    @AlgorithmParameter(name = "schools ratio in middle/high stage (G2)")
    private double highSchoolRatio = 0.1; // top 10% are schools

    private final double levyBeta = 1.5;     // Eq. (7)
    private final double chaosAlpha = 4.0;   // Eq. (1)
    // TODO: verify all values against source code (source code wins over paper)
    private final ManhattanDistance manhattan = new ManhattanDistance();
    @AlgorithmParameter(name = "debug")
    private boolean isDebug;

    // DEV: print the whole population after every generation (for comparison with source code)
    public static boolean printPopulation = false;

    private ArrayList<NumberSolution<Double>> population;
    private NumberSolution<Double> best;
    private int maxIt;

    public ECO() {
        this(40, false); // N = 40 recommended in paper
    }

    public ECO(int popSize) {
        this(popSize, false);
    }

    public ECO(int popSize, boolean isDebug) {
        super();
        this.popSize = popSize;
        this.isDebug = isDebug;

        au = new Author("Gal Habjan", "TODO@student.um.si");
        ai = new AlgorithmInfo("ECO", "Educational Competition Optimizer",
                "@article{lian2024eco,"
                        + "  title={The Educational Competition Optimizer},"
                        + "  author={Lian, Junbo and Zhu, Ting and Ma, Ling and Wu, Xincan and Heidari, Ali Asghar and Chen, Yi and Chen, Huiling and Hui, Guohua},"
                        + "  journal={International Journal of Systems Science},"
                        + "  year={2024}}"
        );
    }

    @Override
    public NumberSolution<Double> execute(Task<NumberSolution<Double>, DoubleProblem> task) throws StopCriterionException {
        this.task = task;
        best = null;
        int dim = this.task.problem.getNumberOfDimensions();
        maxIt = 10000;
        if (task.getStopCriterion() == StopCriterion.ITERATIONS) {
            maxIt = task.getMaxIterations();
        } else if (task.getStopCriterion() == StopCriterion.EVALUATIONS) {
            maxIt = (task.getMaxEvaluations() - popSize) / popSize;
        }

        initPopulation();
        population.sort(new ProblemComparator<>(task.problem)); // best first

        int primaryCount = (int) Math.round(popSize * primarySchoolRatio);
        int highSchoolCount = (int) Math.round(popSize * highSchoolRatio);
        while (!task.isStopCriterion()) {
            int t = task.getNumberOfIterations() + 1; // MATLAB i: 1..maxIt
            double random1 = RNG.nextUniform();       // R1
            double random2 = RNG.nextUniform();       // R2

            double progress = (double) t / maxIt;
            double P = 4 * RNG.nextGaussian() * (1 - progress);
            double E = (Math.PI * t) / (P * maxIt);
            double w = 0.1 * Math.log(2 - progress);
            int stage = t % 3; // 1 = primary, 2 = middle, 0 = high

            ArrayList<NumberSolution<Double>> newPopulation = new ArrayList<>(popSize);
            for (int sidx = 0; sidx < popSize; sidx++) {
                double[] x = Util.toDoubleArray(population.get(sidx).getVariables());
                double[] newPosition = new double[dim];

                if (stage == 1) {
                    // Stage 1: primary school
                    if (sidx < primaryCount) {
                        // plain sum / dim as MATLAB; StatUtils.mean adds a correction pass
                        double mean = 0;
                        for (double v : x) mean += v;
                        mean /= dim;
                        double[] levyValues = levy(dim);
                        for (int d = 0; d < dim; d++) {
                            newPosition[d] = x[d] + w * (mean - x[d]) * levyValues[d];
                        }
                    } else {
                        double[] school = close(sidx, 1);
                        double r = RNG.nextGaussian();
                        for (int d = 0; d < dim; d++) {
                            newPosition[d] = x[d] + w * (school[d] - x[d]) * r;
                        }
                    }
                } else if (stage == 2) {
                    // Stage 2: middle school
                    if (sidx < highSchoolCount) {

                        double[] gBest = Util.toDoubleArray(best.getVariables());
                        double[] popMean = populationMean(dim);
                        double factor = Math.exp(progress - 1);
                        double[] levyValues = levy(dim);
                        for (int d = 0; d < dim; d++) {
                            newPosition[d] = x[d] + (gBest[d] - popMean[d]) * factor * levyValues[d];
                        }
                    } else {
                        double[] school = close(sidx, 2);
                        for (int d = 0; d < dim; d++) {
                            if (random1 < giftedThreshold) {
                                newPosition[d] = x[d] - w * school[d] - P * (E * w * school[d] - x[d]);
                            } else {
                                newPosition[d] = x[d] - w * school[d] - P * (w * school[d] - x[d]);
                            }
                        }
                    }
                } else {
                    // Stage 3: high school
                    double[] gBest = Util.toDoubleArray(best.getVariables());
                    if (sidx < highSchoolCount) {
                        double r1 = RNG.nextGaussian();
                        double r2 = RNG.nextGaussian();
                        for (int d = 0; d < dim; d++) {
                            newPosition[d] = x[d] + (gBest[d] - x[d]) * r1 - (gBest[d] - x[d]) * r2;
                        }
                    } else {
                        for (int d = 0; d < dim; d++) {
                            if (random2 < giftedThreshold) {
                                newPosition[d] = gBest[d] - P * (E * gBest[d] - x[d]);
                            } else {
                                newPosition[d] = gBest[d] - P * (gBest[d] - x[d]);
                            }
                        }
                    }
                }

                task.problem.makeFeasible(newPosition);

                if (task.isStopCriterion()) {
                    newPopulation.add(population.get(sidx));
                    continue;
                }
                NumberSolution<Double> candidate = new NumberSolution<>(Util.toDoubleArrayList(newPosition));
                task.eval(candidate);


                if (task.problem.isFirstBetter(population.get(sidx), candidate)) {
                    newPopulation.add(population.get(sidx));
                } else {
                    newPopulation.add(candidate);
                }
                updateBest(candidate);
            }

            population = newPopulation;
            population.sort(new ProblemComparator<>(task.problem));

            if (printPopulation) printPopulation(t);
            task.incrementNumberOfIterations();
        }
        return best;
    }

    private void initPopulation() throws StopCriterionException {
        population = new ArrayList<NumberSolution<Double>>();
        int dim = this.task.problem.getNumberOfDimensions();

        for (int i = 0; i < popSize; i++) {
            if (task.isStopCriterion())
                break;
            ArrayList<Double> vars = new ArrayList<>(dim);
            for (int d = 0; d < dim; d++) {
                double x0 = RNG.nextUniform();
                double x = chaosAlpha * x0 * (1 - x0);
                double ub = this.task.problem.upperLimit.get(d);
                double lb = this.task.problem.lowerLimit.get(d);
                double value = (ub - lb) * x + lb;
                if (value > ub) value = ub;
                if (value < lb) value = lb;
                vars.add(value);
            }
            population.add(new NumberSolution<>(vars));
        }
        for (NumberSolution<Double> solution : population) {
            if (task.isStopCriterion())
                break;
            task.eval(solution);
            updateBest(solution);
        }
        if (printPopulation) printPopulation(-1); // DEV
    }

    /**
     * Levy flight step vector (Mantegna's algorithm), Eq. (7).
     * Equivalent to Levy(d) in the MATLAB source.
     *
     * @param dim number of dimensions
     * @return vector of dim Levy-distributed steps
     */
    private double[] levy(int dim) {
        double sigma = Math.pow(
                (Gamma.gamma(1 + levyBeta) * Math.sin(Math.PI * levyBeta / 2))
                        / (Gamma.gamma((1 + levyBeta) / 2) * levyBeta * Math.pow(2, (levyBeta - 1) / 2)),
                1.0 / levyBeta);
        // MATLAB draws all u first, then all v
        double[] u = new double[dim];
        for (int j = 0; j < dim; j++) {
            u[j] = RNG.nextGaussian() * sigma;
        }
        double[] step = new double[dim];
        for (int j = 0; j < dim; j++) {
            double v = RNG.nextGaussian();
            step[j] = u[j] / Math.pow(Math.abs(v), 1.0 / levyBeta);
        }
        return step;
    }

    /**
     * Mean of the population per dimension, equivalent to mean(X) in MATLAB
     * (column mean of the N x dim matrix).
     */
    private double[] populationMean(int dim) {
        double[] mean = new double[dim];
        for (NumberSolution<Double> s : population) {
            for (int d = 0; d < dim; d++) {
                mean[d] += s.getValue(d);
            }
        }
        for (int d = 0; d < dim; d++) {
            mean[d] /= population.size();
        }
        return mean;
    }

    private double[] close(int sidx, int schoolType) {

        double[] out = Util.toDoubleArray(population.get(0).getVariables());
        double[] student = Util.toDoubleArray(population.get(sidx).getVariables());

        double bestDist = manhattan.compute(out, student);
        int count = schoolType == 1 ? (int) Math.round(popSize * primarySchoolRatio) : (int) Math.round(popSize * highSchoolRatio);


        for (int i = 0; i < count; i++) {
            double[] school = Util.toDoubleArray(population.get(i).getVariables());

            double dist = manhattan.compute(school, student);
            if (dist < bestDist) {
                out = school;
                bestDist = dist;
            }
        }

        return out;
    }

    private void updateBest(NumberSolution<Double> candidate) {
        if (best == null || task.problem.isFirstBetter(candidate, best)) {
            best = new NumberSolution<>(candidate);
            if (isDebug) {
                System.out.println("Evals: " + task.getNumberOfEvaluations() + " best: " + best);
            }
        }
    }

    // DEV
    private void printPopulation(int generation) {
        System.out.println("=== Generation " + generation + " ===");
        for (int i = 0; i < population.size(); i++) {
            NumberSolution<Double> s = population.get(i);
            System.out.println(i + " fit=" + s.getEval() + " x=" + s.getVariables());
        }
    }

    @Override
    public void resetToDefaultsBeforeNewRun() {
    }
}
