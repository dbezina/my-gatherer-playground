package org.bezina.sec06;

import org.bezina.sec06.externalservice.Client;
import org.bezina.sec06.util.GatherersUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.stream.IntStream;
import java.util.stream.Stream;

public class Lec04AggregateConcurrent {
    private static final Logger log = LoggerFactory.getLogger(Lec04AggregateConcurrent.class);

    record ProductAggregate(String name, int rating){};
    public static void main(String[] args) {
//        Stream.of(1)
//                .gather(GatherersUtil.executeConcurrent(Lec04AggregateConcurrent::getAggregate))
//                .forEach(System.out::println);
        //Stream.of(1)
        IntStream.rangeClosed(1, 20)
                .boxed()
                .gather(GatherersUtil.aggregateConcurrent(
                       Client:: getProduct,
                       Client:: getRating,
                       ProductAggregate::new
                ))
                .forEach(System.out::println);

    }
//    private static ProductAggregate getAggregate(int id) {
//        return new ProductAggregate(
//                Client.getProduct(id)
//                ,Client.getRating(id)
//                );
//    }
}
