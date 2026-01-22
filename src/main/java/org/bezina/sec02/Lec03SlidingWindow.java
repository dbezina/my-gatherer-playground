package org.bezina.sec02;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.stream.Gatherer;
import java.util.stream.Stream;

public class Lec03SlidingWindow {
    private static final Logger log = LoggerFactory.getLogger(Lec03SlidingWindow.class.getName());

    static void main() {
        Stream.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10)
                //.distinct()
               // .gather(myDistinct())
                .gather(slidingAverage(5))
                .forEach(i-> log.info("received {}", i));
    }
    private static <T extends  Number> Gatherer<T,?,Double> slidingAverage(int windowSize){
        return Gatherer.ofSequential(
                () -> new MovingAverageCalculator(windowSize,0, 0,0),
                Gatherer.Integrator.ofGreedy(
                        (slidingWindow,element,downstream)->{

                            //int index = (slidingWindow.start + slidingWindow.count) % windowSize;
                            slidingWindow.addElement(element);
                            double slidingAverage = slidingWindow.compute();

                            return downstream.push(slidingAverage);

                        }
                )
        );
    }

    private static class MovingAverageCalculator <T extends Number> {
        private final int windowSize;
        private int start;
        private double sum;
        private int count;
        private final double[] window;

        public MovingAverageCalculator(int windowSize, int start, double sum, int count) {
            this.windowSize = windowSize;
            this.start = start;
            this.sum = sum;
            this.count = count;
            this.window = new double[windowSize];
        }
        public void addElement(Number element){
            if (count < windowSize){
                int index = (start+count)% windowSize;
                window[index] = element.doubleValue();
                sum += window[index];
                count++;
            }

            else if (count==windowSize){
                this.sum = this.sum - window[start]+element.doubleValue();
                int index = (start+count)% windowSize;
                start = (start + 1) % windowSize;
                window[index] = element.doubleValue();
            }

        }

        public Double compute() {
            return( sum/count);
        }
    }


}
