package syos.util;

import java.util.concurrent.*;


 
public class ConcurrencyManager {

    
    private static final BlockingQueue<Runnable> requestQueue = new LinkedBlockingQueue<>(100);

    
    private static final ExecutorService threadPool = new ThreadPoolExecutor(
        5,                      
        5,                       
        60L, TimeUnit.SECONDS,  
        requestQueue            
    );

    
    private static int taskCount = 0;

    public static synchronized <T> Future<T> submitTask(Callable<T> task) {
        taskCount++;
        int taskId = taskCount;
        System.out.println("[ConcurrencyManager] Task #" + taskId + " submitted | Queue size: " + requestQueue.size());

        return threadPool.submit(() -> {
            System.out.println("[ConcurrencyManager] Task #" + taskId + " STARTED by " + Thread.currentThread().getName());
            T result = task.call();
            System.out.println("[ConcurrencyManager] Task #" + taskId + " COMPLETED by " + Thread.currentThread().getName());
            return result;
        });
    }

    public static int getQueueSize() {
        return requestQueue.size();
    }

    public static int getTaskCount() {
        return taskCount;
    }

    public static void shutdown() {
        threadPool.shutdown();
    }
}