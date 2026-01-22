package org.bezina.sec06;

import org.bezina.sec06.externalservice.Client;
import org.bezina.sec06.util.GatherersUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.stream.Gatherers;
import java.util.stream.IntStream;

public class Lec01MapConcurrent {
    private static final Logger log = LoggerFactory.getLogger(Lec01MapConcurrent.class);

    static void main() {
   //     log.info(Client.getProduct(2));
//        IntStream.rangeClosed(1, 20)
//                .boxed()
//                .gather(Gatherers.mapConcurrent(
//                        10,
//                        Client::getProduct
//                ))
//                .forEach(log::info);

//        IntStream.rangeClosed(1, 20)
//                .boxed()
//                .gather(GatherersUtil.executeConcurrent(
//                        Client::getProduct,
//                        10
//                ))
//         //       .limit(3)
//                .forEach(log::info);

        IntStream.rangeClosed(-3, 20)
                .boxed()
                .gather(GatherersUtil.executeConcurrentDelayError(
                        Client::getProduct,
                        5
                ))
                //.limit(3)
                .forEach(log::info);
    }
}
