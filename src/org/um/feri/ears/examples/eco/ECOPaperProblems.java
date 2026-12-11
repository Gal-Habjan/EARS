package org.um.feri.ears.examples.eco;

import org.um.feri.ears.problems.DoubleProblem;
import org.um.feri.ears.problems.unconstrained.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ECOPaperProblems {

    private static final int DIM = 30;

    public static List<DoubleProblem> all() {
        List<DoubleProblem> problems = new ArrayList<>();
        problems.add(new Sphere(DIM));
        problems.add(bounds(new Schwefel222(DIM), -10, 10));
        problems.add(new F3());
        problems.add(new F4());
        problems.add(bounds(new RosenbrockDeJong2(DIM), -30, 30));
        problems.add(new F6());
        problems.add(new Quartic(DIM, true));
        problems.add(new Schwefel226(DIM));
        problems.add(new Rastrigin(DIM));
        problems.add(new Ackley1(DIM));
        problems.add(new Griewank(DIM));
        problems.add(new Penalized(DIM));
        problems.add(new F13());
        problems.add(new Foxholes());
        problems.add(new Kowalik());
        problems.add(new SixHumpCamelBack());
        problems.add(new Branin1());
        problems.add(new GoldsteinPrice());
        problems.add(new Hartman3());
        problems.add(new Hartman6());
        problems.add(new Shekel5());
        problems.add(new Shekel7());
        problems.add(new Shekel10());

        for (int i = 0; i < problems.size(); i++) {
            problems.get(i).setName("F" + (i + 1));
        }
        return problems;
    }

    private static DoubleProblem bounds(DoubleProblem problem, double lower, double upper) {
        problem.lowerLimit = new ArrayList<>(Collections.nCopies(problem.getNumberOfDimensions(), lower));
        problem.upperLimit = new ArrayList<>(Collections.nCopies(problem.getNumberOfDimensions(), upper));
        return problem;
    }

    private static class F3 extends DoubleProblem {
        F3() {
            super("F3", DIM, 1, 1, 0);
            bounds(this, -100, 100);
        }

        @Override
        public double eval(double[] x) {
            double fitness = 0;
            double sum = 0;
            for (double v : x) {
                sum += v;
                fitness += sum * sum;
            }
            return fitness;
        }
    }

    private static class F4 extends DoubleProblem {
        F4() {
            super("F4", DIM, 1, 1, 0);
            bounds(this, -100, 100);
        }

        @Override
        public double eval(double[] x) {
            double max = 0;
            for (double v : x) {
                max = Math.max(max, Math.abs(v));
            }
            return max;
        }
    }

    private static class F6 extends DoubleProblem {
        F6() {
            super("F6", DIM, 1, 1, 0);
            bounds(this, -100, 100);
        }

        @Override
        public double eval(double[] x) {
            double fitness = 0;
            for (double v : x) {
                fitness += (v + 0.5) * (v + 0.5);
            }
            return fitness;
        }
    }

    private static class F13 extends DoubleProblem {
        F13() {
            super("F13", DIM, 1, 1, 0);
            bounds(this, -50, 50);
        }

        @Override
        public double eval(double[] x) {
            int d = x.length;
            double sum = Math.pow(Math.sin(3 * Math.PI * x[0]), 2);
            for (int i = 0; i < d - 1; i++) {
                sum += Math.pow(x[i] - 1, 2) * (1 + Math.pow(Math.sin(3 * Math.PI * x[i + 1]), 2));
            }
            sum += Math.pow(x[d - 1] - 1, 2) * (1 + Math.pow(Math.sin(2 * Math.PI * x[d - 1]), 2));

            double penalty = 0;
            for (double v : x) {
                if (v > 5) penalty += 100 * Math.pow(v - 5, 4);
                else if (v < -5) penalty += 100 * Math.pow(-v - 5, 4);
            }
            return 0.1 * sum + penalty;
        }
    }
}
