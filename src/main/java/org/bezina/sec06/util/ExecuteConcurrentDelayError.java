package org.bezina.sec06.util;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorCompletionService;
import java.util.concurrent.ExecutorService;
import java.util.function.Function;
import java.util.stream.Gatherer;

class ExecuteConcurrentDelayError<T, R>{
    private int taskCount;
    private final int maxConcurrency;
    private final List<Throwable> errors;
    private final Function<T, R> function;
    private final ExecutorService executor;
    private final ExecutorCompletionService<R> completionService;

    public ExecuteConcurrentDelayError(ExecutorService executorService, Function<T, R> function, int maxConcurrency) {
    //    this.taskCount = taskCount;
        this.errors = new ArrayList<>();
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
        return this.emitNextCompleteResult(downstream);
    }
    void finish (Gatherer.Downstream<? super R> downstream){
        var shouldContinue = !downstream.isRejecting();
        for (int i = 0; i < this.taskCount && shouldContinue; i++) {
            shouldContinue = this.emitNextCompleteResult(downstream);
        }
        this.executor.shutdownNow(); // it will cancel if there's any pending task
        if (shouldContinue&& !errors.isEmpty()){
            throwExecutionException();
        }
    }

    private boolean emitNextCompleteResult(Gatherer.Downstream<? super R> downstream){
        try {
            //если результат уже есть → вернётся сразу
            //
            //если нет → поток паркуется, не жжёт CPU
            //
            //С виртуальными потоками это вообще идеально.
            var future = this.completionService.take();
            return switch (future.state()) {
                case SUCCESS -> downstream.push(future.resultNow());
                case FAILED -> {
                    errors.add(future.exceptionNow());
                    yield true;
                }
                default -> true;
            };

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    private void throwExecutionException(){
        var exception = new RuntimeException("Delayed Execution Exception");
        this.errors.forEach(exception::addSuppressed);
        throw exception;
    }

}
