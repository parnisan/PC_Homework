import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.LockSupport;

public class Homework7 {

    static final class Semaphore {
        private final AtomicInteger permits;
        private final ConcurrentLinkedQueue<Thread> queue = new ConcurrentLinkedQueue<>();

        Semaphore(int permits) {
            this.permits = new AtomicInteger(permits);
        }

        public void acquire(int n) {
            Thread current = Thread.currentThread();
            boolean interrupted = false;
            queue.add(current);
            while (queue.peek() != current || permits.get() < n) {
                LockSupport.park(this);
                if (Thread.interrupted()) {
                    interrupted = true;
                }
            }

            permits.addAndGet(-n);
            queue.poll();
            LockSupport.unpark(queue.peek());
            if (interrupted) {
                current.interrupt();
            }
        }

        public void release(int n) {
            permits.addAndGet(n);
            LockSupport.unpark(queue.peek());
        }
    }

}
