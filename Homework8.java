import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.LockSupport;

public class Homework8 {

    static final class Barrier {
        private final AtomicInteger remaining;
        private final ConcurrentLinkedQueue<Thread> queue = new ConcurrentLinkedQueue<>();

        Barrier(int n) {
            this.remaining = new AtomicInteger(n);
        }

        public void await() {
            Thread current = Thread.currentThread();
            queue.add(current);

            if (remaining.decrementAndGet() <= 0) {
                queue.forEach(LockSupport::unpark);
                return;
            }

            boolean interrupted = false;
            while (remaining.get() > 0) {
                LockSupport.park(this);
                if (Thread.interrupted()) {
                    interrupted = true;
                }
            }
            if (interrupted) {
                current.interrupt();
            }
        }
    }

}
