package org.bezina.sec04;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Gatherer;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class Lec02ParallelMax {

    private static final Logger log = LoggerFactory.getLogger(Lec02ParallelMax.class);

    static void main() {
        IntStream.range(0, 10)
                .boxed()
                .parallel()
                .gather(maxInteger())
                .forEach(i -> log.info("count {}", i));
    }

    private static Gatherer<Integer, ?, Integer> maxInteger() {

        return Gatherer.of(
                () -> new int[1],
                Gatherer.Integrator.ofGreedy(
                        (state, element, downstream) -> {
                            state[0] = Math.max(state[0], element);
                            return true;
                        }
                ),
                (state1, state2) -> {
                    state1[0] = Math.max(state1[0], state2[0]);
                    return state1;
                },
                (state, downstream) ->
                        downstream.push(state[0])
        );
    }

}
