package org.bezina.sec01;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Gatherer;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class Lec06TakeUntil {

    private static final Logger log = LoggerFactory.getLogger(Lec06TakeUntil.class);

    public static void main(String[] args) {

        Stream.of(1,3,5,6,7,8,9,10)
              //  .boxed()
              //  .parallel() // even if parallel sequential will work 1 by 1
              //  .gather(filter(i -> i % 3 == 0))
             //   .flatMap(Lec05CustomFlatMap::toLetters)
                .gather(takeUntil((i)->i%2==0))
             //   .limit(3)
                .forEach(item -> log.info("received: {}", item));

    }


    private static <T> Gatherer<T, Void, T> takeUntil (Predicate<T> predicate) {
        return Gatherer.ofSequential(
                Gatherer.Integrator.of(
                        (state, element, downstream) ->
                         downstream.push(element)&&predicate.negate().test(element)

                )
        );

    }

}
