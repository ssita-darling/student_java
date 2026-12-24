package edu.course.lab08;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

/** Обрабатывает элементы независимо, не завершает переданный пул потоков. */
public final class BatchProcessor<T, R> {

    public List<TaskResult<R>> processSequentially(
            List<T> inputs,
            TaskFunction<T, R> function) {
        Objects.requireNonNull(inputs, "inputs");
        Objects.requireNonNull(function, "function");
        List<TaskResult<R>> results = new ArrayList<>(inputs.size());
        for (int i = 0; i < inputs.size(); i++) {
            try {
                results.add(TaskResult.success(i, function.apply(inputs.get(i))));
            } catch (InterruptedException exception) {
                // Сигнатура последовательного метода не допускает проверяемых исключений; сохраняем сигнал прерывания.
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Sequential processing interrupted", exception);
            } catch (Exception exception) {
                results.add(TaskResult.failure(i, exception));
            }
        }
        return results;
    }

    public List<TaskResult<R>> processConcurrently(
            List<T> inputs,
            TaskFunction<T, R> function,
            ExecutorService executor) throws InterruptedException {
        Objects.requireNonNull(inputs, "inputs");
        Objects.requireNonNull(function, "function");
        Objects.requireNonNull(executor, "executor");
        List<Future<TaskResult<R>>> futures = new ArrayList<>(inputs.size());
        // Отправляем задачи в порядке входа; каждая возвращает результат без изменения общего состояния.
        for (int i = 0; i < inputs.size(); i++) {
            final int index = i;
            final T input = inputs.get(i);
            Callable<TaskResult<R>> task = () -> {
                try {
                    return TaskResult.success(index, function.apply(input));
                } catch (Exception exception) {
                    // Прерывание нельзя незаметно обработать как обычную ошибку элемента.
                    if (exception instanceof InterruptedException) {
                        Thread.currentThread().interrupt();
                        throw exception;
                    }
                    return TaskResult.failure(index, exception);
                }
            };
            futures.add(executor.submit(task));
        }
        List<TaskResult<R>> results = new ArrayList<>(inputs.size());
        for (int i = 0; i < futures.size(); i++) {
            try {
                results.add(futures.get(i).get());
            } catch (InterruptedException exception) {
                // Прерывание обрабатывает вызывающий код, который также управляет жизненным циклом пула потоков.
                Thread.currentThread().interrupt();
                throw exception;
            } catch (ExecutionException exception) {
                Throwable cause = exception.getCause();
                if (cause instanceof InterruptedException) {
                    Thread.currentThread().interrupt();
                    throw (InterruptedException) cause;
                }
                Exception error = cause instanceof Exception ? (Exception) cause : new Exception(cause);
                results.add(TaskResult.failure(i, error));
            }
        }
        return results;
    }
}
