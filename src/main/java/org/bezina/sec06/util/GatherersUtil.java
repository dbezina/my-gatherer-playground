package org.bezina.sec06.util;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.function.Function;
import java.util.stream.Gatherer;
import java.util.stream.Gatherers;
import java.util.stream.Stream;

public class GatherersUtil {
    public static <T,R> Gatherer<T,?,R> executeConcurrent(Function<T,R> function ) {
        return executeConcurrent(function, 1000);
    }


        public static <T,R> Gatherer<T,?,R> executeConcurrent(Function<T,R> function,  int maxConcurrency){
        return Gatherer.ofSequential(
                ()->new ExecuteConcurrent<T,R>(Executors.newVirtualThreadPerTaskExecutor(),function, maxConcurrency),
                Gatherer.Integrator.ofGreedy(
                        ExecuteConcurrent::integrate
                ),
                ExecuteConcurrent::finish
        );
    }

    public static <T,R> Gatherer<T,?,R> executeConcurrentDelayError(Function<T,R> function) {
        return executeConcurrentDelayError(function,1000);
    }

        public static <T,R> Gatherer<T,?,R> executeConcurrentDelayError(Function<T,R> function,  int maxConcurrency){
        return Gatherer.ofSequential(
                ()->new ExecuteConcurrentDelayError<T,R>(Executors.newVirtualThreadPerTaskExecutor(),function, maxConcurrency),
                Gatherer.Integrator.ofGreedy(
                        ExecuteConcurrentDelayError::integrate
                ),
                ExecuteConcurrentDelayError::finish
        );
    }
}
