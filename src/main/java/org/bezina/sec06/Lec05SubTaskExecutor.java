package org.bezina.sec06;

import org.bezina.sec06.externalservice.Client;
import org.bezina.sec06.util.GatherersUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.stream.IntStream;

public class Lec05SubTaskExecutor {
    private static final Logger log = LoggerFactory.getLogger(Lec05SubTaskExecutor.class);

    record ProductAggregate(String name, int rating) {
    }

    public static void main(String[] args) {

        IntStream.rangeClosed(0, 100)
                .boxed()
                .gather(GatherersUtil.aggregateConcurrent((subTaskExecutor, id) -> {
                    var product = subTaskExecutor.execute( ()-> Client.getProduct(id));
                    var rating = subTaskExecutor.execute( ()-> Client.getRating(id));
                    return new ProductAggregate(
                            product.onError((ex)-> "n/a").get(),
                            rating.onError((ex)-> -1).get());
                }))
                .forEach(pa -> log.info("{}", pa));

    }
}
