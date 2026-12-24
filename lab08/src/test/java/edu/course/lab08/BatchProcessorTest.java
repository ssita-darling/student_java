package edu.course.lab08;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;

class BatchProcessorTest {
    private final BatchProcessor<double[], ChunkStatistics> processor = new BatchProcessor<>();
    private final TaskFunction<double[], ChunkStatistics> analyze = DatasetChunkProcessor::analyze;

    @Test void emptyInputProducesEmptyResult() throws InterruptedException {
        assertTrue(processor.processSequentially(List.of(), analyze).isEmpty());
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            assertTrue(processor.processConcurrently(List.of(), analyze, executor).isEmpty());
        } finally { executor.shutdown(); }
    }

    @Test void sequentialProcessingKeepsSuccessfulItemsAfterErrors() {
        List<double[]> input = List.of(new double[] {2, 4}, new double[0], new double[] {5});
        List<TaskResult<ChunkStatistics>> result = processor.processSequentially(input, analyze);
        assertEquals(3, result.size());
        assertEquals(0, result.get(0).index());
        assertTrue(result.get(0).isSuccess());
        assertEquals(6, result.get(0).value().sum(), 1e-9);
        assertEquals(1, result.get(1).index());
        assertFalse(result.get(1).isSuccess());
        assertInstanceOf(IllegalArgumentException.class, result.get(1).error());
        assertTrue(result.get(2).isSuccess());
        assertEquals(5, result.get(2).value().mean(), 1e-9);
    }

    @Test void concurrentProcessingKeepsOrderAndErrorsAndLeavesInputUnchanged() throws Exception {
        List<double[]> input = new ArrayList<>(List.of(new double[] {1, 3}, new double[0], new double[] {6}));
        List<double[]> original = new ArrayList<>(input);
        ExecutorService executor = Executors.newFixedThreadPool(3);
        try {
            List<TaskResult<ChunkStatistics>> result = processor.processConcurrently(input, analyze, executor);
            assertEquals(3, result.size());
            assertEquals(0, result.get(0).index());
            assertTrue(result.get(0).isSuccess());
            assertEquals(2, result.get(0).value().mean(), 1e-9);
            assertEquals(1, result.get(1).index());
            assertFalse(result.get(1).isSuccess());
            assertEquals(2, result.get(2).index());
            assertTrue(result.get(2).isSuccess());
            assertEquals(6, result.get(2).value().sum(), 1e-9);
            assertEquals(original, input);
            assertFalse(executor.isShutdown()); // BatchProcessor не должен завершать пул потоков вызывающего кода.
        } finally { executor.shutdown(); }
        assertTrue(executor.isShutdown());
    }

    @Test void concurrentResultsFollowInputEvenWhenCompletionOrderDiffers() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(3);
        CountDownLatch laterTasksFinished = new CountDownLatch(2);
        try {
            BatchProcessor<Integer, Integer> processor = new BatchProcessor<>();
            List<TaskResult<Integer>> result = processor.processConcurrently(List.of(0, 1, 2), input -> {
                if (input == 0) {
                    if (!laterTasksFinished.await(5, TimeUnit.SECONDS)) {
                        throw new IllegalStateException("Later tasks did not finish");
                    }
                } else {
                    laterTasksFinished.countDown();
                }
                return input * 10;
            }, executor);
            assertEquals(List.of(0, 1, 2), result.stream().map(TaskResult::index).toList());
            assertEquals(List.of(0, 10, 20), result.stream().map(TaskResult::value).toList());
            assertTrue(result.stream().allMatch(TaskResult::isSuccess));
        } finally { executor.shutdownNow(); }
    }

    @Test void processesSingleItem() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<ChunkStatistics>> result = processor.processConcurrently(List.of(new double[] {10}), analyze, executor);
            assertEquals(1, result.size());
            assertEquals(10, result.get(0).value().mean(), 1e-9);
        } finally { executor.shutdown(); }
    }

    @Test void propagatesCallerInterruption() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(1);
        try {
            CountDownLatch entered = new CountDownLatch(1);
            Thread current = Thread.currentThread();
            Thread interrupter = new Thread(() -> {
                try {
                    if (entered.await(5, TimeUnit.SECONDS)) current.interrupt();
                } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            });
            interrupter.start();
            try {
                assertThrows(InterruptedException.class, () -> processor.processConcurrently(
                    List.of(new double[] {1}), input -> {
                        entered.countDown();
                        new CountDownLatch(1).await();
                        return DatasetChunkProcessor.analyze(input);
                    }, executor));
                assertTrue(Thread.currentThread().isInterrupted());
            } finally {
                Thread.interrupted(); // Сбрасываем флаг прерывания, чтобы не повлиять на другие тесты JUnit.
                interrupter.join(5000);
            }
        } finally { executor.shutdownNow(); }
    }
}
