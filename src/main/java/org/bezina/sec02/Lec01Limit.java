package org.bezina.sec02;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Gatherer;
import java.util.stream.Stream;

public class Lec01Limit {
    private static final Logger log = LoggerFactory.getLogger(Lec01Limit.class.getName());

    static void main() {
        Stream.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10)
                //.limit(3)
                .gather(myLimit(3))
                .forEach(i-> log.info("received {}", i));
    }
    private static <T,A> Gatherer<T,?,T> myLimit(int maxSize){
        return Gatherer.ofSequential(
                () -> new int[1],
                (counter,element,downstream)->{
                    log.info("counter: {}",counter[0]);
                    if (counter[0] < maxSize){
                        counter[0]++;
                        return (downstream.push(element))&&(counter[0]<maxSize);
                        //to avoid  extra function call!!!
                    }
                    return false;
                }
        );
    }
}
