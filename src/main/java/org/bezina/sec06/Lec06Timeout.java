package org.bezina.sec06;

import org.bezina.sec06.externalservice.Client;
import org.bezina.sec06.util.GatherersUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.time.Instant;
import java.util.stream.Gatherer;
import java.util.stream.IntStream;

public class Lec06Timeout {
    private static final Logger log = LoggerFactory.getLogger(Lec06Timeout.class);

    record ProductAggregate(String name, int rating) {
    }

    public static void main(String[] args) {

        IntStream.rangeClosed(1, 5)
                .boxed()
                .gather(GatherersUtil.aggregateConcurrent((subTaskExecutor, id) -> {
                    var product = subTaskExecutor.execute(() -> Client.getProduct(id));
                    var rating = subTaskExecutor.execute(() -> Client.getRating(id));
                    return new ProductAggregate(product.get(), rating.get());
                }))
                .gather(timeout(Duration.ofMillis(10500)))
                //should be independent whether we get item or not
                .forEach(pa -> log.info("{}", pa));

    }

    private static <T> Gatherer<T, ?, T> timeout(Duration duration) {
        return Gatherer.ofSequential(
                () -> Instant.now().plus(duration), // deadline
                Gatherer.Integrator.of((deadline, element, downstream) -> {
                    return Instant.now().isBefore(deadline) && downstream.push(element);
                })
        );
    }
}
