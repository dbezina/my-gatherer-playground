package org.bezina.sec04;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Gatherer;
import java.util.stream.IntStream;

public class Lec03ParallelTop {

    private static final Logger log = LoggerFactory.getLogger(Lec03ParallelTop.class);

    static void main() {
        IntStream.range(0, 10)
                .boxed()
                .parallel()
                //  .gather(topN(int n))
                .forEach(i -> log.info("topN {}",i));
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


        void finish(Gatherer.Downstream<? super Long> downstream) {
            log.info("called finish");
            downstream.push(this.count);
        }

    }

}
