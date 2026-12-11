package org.um.feri.ears.examples.eco;

import org.um.feri.ears.algorithms.NumberAlgorithm;
import org.um.feri.ears.algorithms.so.abc.ABC;
import org.um.feri.ears.algorithms.so.de.jade.JADE;
import org.um.feri.ears.algorithms.so.eco.ECO;
import org.um.feri.ears.algorithms.so.gwo.GWO;
import org.um.feri.ears.algorithms.so.pso.PSO;
import org.um.feri.ears.algorithms.so.random.RandomSearch;
import org.um.feri.ears.benchmark.Benchmark;
import org.um.feri.ears.benchmark.CEC2015Benchmark;
import org.um.feri.ears.benchmark.RPUOed30Benchmark;

import java.util.ArrayList;

/**
 * Benchmark required by the assignment: ECO, RandomSearch, ABC, PSO, GWO, JADE, 10 runs.
 * First run with USE_CEC2015 = false (fast), then true (takes hours).
 */
public class ECOBenchmark {

    static final boolean USE_CEC2015 = true;

    public static void main(String[] args) {
        Benchmark.printInfo = true;

        ArrayList<NumberAlgorithm> algorithms = new ArrayList<>();
        algorithms.add(new ECO());
        algorithms.add(new RandomSearch());
        algorithms.add(new ABC());
        algorithms.add(new PSO());
        algorithms.add(new GWO());
        algorithms.add(new JADE());

        if (USE_CEC2015) {
            CEC2015Benchmark benchmark = new CEC2015Benchmark();
            benchmark.addAlgorithms(algorithms);
            benchmark.run(10);
        } else {
            RPUOed30Benchmark benchmark = new RPUOed30Benchmark();
            benchmark.addAlgorithms(algorithms);
            benchmark.run(10);
        }
    }
}
