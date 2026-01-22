package org.bezina.sec02;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.stream.Gatherer;
import java.util.stream.Stream;

public class Lec02Distinct {
    private static final Logger log = LoggerFactory.getLogger(Lec02Distinct.class.getName());

    static void main() {
        Stream.of(1, 2, 2, 3, 3, 4, 5, 6, 7, 8,2,2,2, 9, 10)
                //.distinct()
               // .gather(myDistinct())
                .gather(myDistinctLimited(5))
                .forEach(i-> log.info("received {}", i));
    }
    private static <T,A> Gatherer<T,?,T> myDistinct(){
        return Gatherer.ofSequential(
                () -> new HashSet<T>(),
                (set,element,downstream)->{
                    log.info("element: {}",element);
                    if (!set.contains(element)){
                        set.add(element);
                        return downstream.push(element);
                        //to avoid  extra function call!!!
                    }
                    return true;
                }
        );
    }

    private static <T,A> Gatherer<T,?,T> myDistinctLimited(int limit){
        return Gatherer.ofSequential(
                () -> new LinkedHashSet<T>(),
                Gatherer.Integrator.ofGreedy(
                (cache,element,downstream)->{
                    if(cache.contains(element)){
                        return true;
                    }
                    if(cache.size() == limit){
                        Iterator<T> it = cache.iterator();
                        it.next();
                        it.remove();
                    }

                    cache.add(element);
                    return downstream.push(element);
                                 }
                    )
                );
    }

}
