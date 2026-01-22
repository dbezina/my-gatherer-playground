package org.bezina.sec06.util;

import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorCompletionService;
import java.util.concurrent.ExecutorService;
import java.util.function.Function;
import java.util.stream.Gatherer;

class ExecuteConcurrent<T, R>{
    private int taskCount;
    private final int maxConcurrency;
    private final Function<T, R> function;
    private final ExecutorService executor;
    private final ExecutorCompletionService<R> completionService;

    public ExecuteConcurrent(ExecutorService executorService, Function<T, R> function, int maxConcurrency) {
    //    this.taskCount = taskCount;
        this.maxConcurrency = maxConcurrency;
        this.function = function;
        this.executor = executorService;
        this.completionService = new ExecutorCompletionService<>(executorService);
    }

    boolean integrate (T element,Gatherer.Downstream<? super R> downstream){
        this.completionService.submit(() -> function.apply(element));
        this.taskCount++;
        if (this.taskCount < maxConcurrency){
            return true;//can accept more
        }
        taskCount--;
        return downstream.push(this.takeNextCompleteResult());
    }
    void finish (Gatherer.Downstream<? super R> downstream){
        var shouldContinue = !downstream.isRejecting();
        for (int i = 0; i < this.taskCount && shouldContinue; i++) {
            shouldContinue = downstream.push(this.takeNextCompleteResult());
        }
        this.executor.shutdownNow(); // it will cancel if there's any pending task
    }

    private R takeNextCompleteResult(){
        try {
            //если результат уже есть → вернётся сразу
            //
            //если нет → поток паркуется, не жжёт CPU
            //
            //С виртуальными потоками это вообще идеально.
            return this.completionService.take().get();
        } catch (InterruptedException |ExecutionException e) {
            throw new RuntimeException(e);
        }
    }

}
