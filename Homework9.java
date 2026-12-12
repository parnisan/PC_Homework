import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

public class Promise<T> {
    private final AtomicReference<T> result = new AtomicReference<>();

    public boolean complete(T value) {
        Objects.requireNonNull(value);

        if (!result.compareAndSet(null, value)) {
            return false;
        }

        synchronized (this) {
            notifyAll();
        }

        return true;
    }

    T get() throws InterruptedException {
        if (result.get() == null) {
            synchronized (this) {
                while (result.get() == null) {
                    wait();
                }
            }
        }

        return result.get();
    }

    boolean isDone() {
        return result.get() != null;
    }

    public Future<T> toFuture() {
        return new Future<>(this);
    }
}

class Future<T> {
    private final Promise<T> promise;

    Future(Promise<T> promise) {
        this.promise = promise;
    }

    public T get() throws InterruptedException {
        return promise.get();
    }

    public boolean isDone() {
        return promise.isDone();
    }
}
