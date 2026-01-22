package org.bezina.sec01;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Gatherer;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class Lec05CustomFlatMap {

    private static final Logger log = LoggerFactory.getLogger(Lec05CustomFlatMap.class);

    public static void main(String[] args) {

        IntStream.rangeClosed(1, 10)
                .boxed()
              //  .parallel() // even if parallel sequential will work 1 by 1
              //  .gather(filter(i -> i % 3 == 0))
             //   .flatMap(Lec05CustomFlatMap::toLetters)
                .gather(myFlatMap(Lec05CustomFlatMap::toLetters))
             //   .limit(3)
                .forEach(item -> log.info("received: {}", item));

    }

    private static Stream<String> toLetters(Integer number) {
        return switch (number) {
            case 1 -> Stream.of("A", "B");
            case 2 -> Stream.of("C", "D", "E");
            default -> Stream.empty();
        };
    }

    private static <T,R> Gatherer<T, Void, R> myFlatMap(Function<T,Stream<R>> function) {
        return Gatherer.of(
                Gatherer.Integrator.ofGreedy(
                        (state, element, downstream) ->
                            function.apply(element).allMatch(downstream::push)//akkMatch to stop if limited

                )
        );
    }

}
