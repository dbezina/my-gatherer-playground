package org.bezina.sec01;

import org.slf4j.LoggerFactory;

import org.slf4j.Logger;

import java.util.stream.Gatherer;
import java.util.stream.IntStream;

public class Lec01Integrator {
    public static final Logger LOGGER = LoggerFactory.getLogger(Lec01Integrator.class);

    static void main() {
        IntStream.rangeClosed(1, 10)
                .boxed()
                .gather(Gatherer.of(new SimpleIntegrator()))
                .limit(4)
                .forEach(item -> LOGGER.info("received: {}", item));
    }
    private static class SimpleIntegrator implements Gatherer.Integrator <Void, Integer, Integer>{
        @Override
        public boolean integrate(Void state, Integer element, Gatherer.Downstream<? super Integer> downstream) {
            LOGGER.info("Integrator state={}, element={}", state, element);
//            for (int i = 0; i < 5 && !downstream.isRejecting(); i++) {
//                LOGGER.info("Before push is Rejecting {}", downstream.isRejecting());
//                downstream.push(1); //not mandatory to push items
//                LOGGER.info("After push is Rejecting {}", downstream.isRejecting());
//            }
            return downstream.push(element); // false means do not send second and the rest items
        }
    }
}
