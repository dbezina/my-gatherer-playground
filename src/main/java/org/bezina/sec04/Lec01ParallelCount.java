package org.bezina.sec04;

import org.bezina.sec03.Lec01Batch;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Gatherer;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class Lec01ParallelCount {

    private static final Logger log = LoggerFactory.getLogger(Lec01ParallelCount.class);

    static void main() {
        IntStream.range(0, 10)
                .boxed()
                .parallel()
                .gather(count())
                .forEach(i -> log.info("count {}", i));
    }

    private static <T> Gatherer<T, ?, Long> count() {
        return Gatherer.of(
                ItemsCounter::new,
                Gatherer.Integrator.ofGreedy((state,
                                              element, downstream) -> state.integrate()),
                ItemsCounter::combine,
                 (itemsCounter,downstream)-> itemsCounter.finish(downstream)

        );
    }


    private static class ItemsCounter {

        private static final AtomicInteger atomicInteger = new AtomicInteger(0); // just to show how many instances are created
        private long count;

        ItemsCounter() {
            this.count = 0;
            log.info("created state object. instance count: {}", atomicInteger.incrementAndGet());
        }

        boolean integrate() {
            this.count++;
            return true;
        }

        ItemsCounter combine(ItemsCounter other) {
            log.info("combining {} - {}", this.count, other.count);
            this.count = this.count + other.count;
            return this;
        }

        void finish(Gatherer.Downstream<? super Long> downstream) {
            log.info("called finish");
            downstream.push(this.count);
        }

    }
}
