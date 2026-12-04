// Lab11_Task2.java

// Shared resource
class Counter {
    private int count = 0;

    // synchronized: only one thread can run this method at a time
    public synchronized void increment() {
        count++;
    }

    public int getCount() {
        return count;
    }
}

// Task that each thread runs
class IncrementTask implements Runnable {
    private final Counter counter;

    public IncrementTask(Counter counter) {
        this.counter = counter;
    }

    @Override
    public void run() {
        for (int i = 0; i < 100; i++) {
            counter.increment();
        }
        System.out.println(Thread.currentThread().getName() + " finished.");
    }
}

public class Lab11_Task2 {
    public static void main(String[] args) throws InterruptedException {
        Counter counter = new Counter();

        Thread t1 = new Thread(new IncrementTask(counter), "Thread-1");
        Thread t2 = new Thread(new IncrementTask(counter), "Thread-2");
        Thread t3 = new Thread(new IncrementTask(counter), "Thread-3");

        t1.start();
        t2.start();
        t3.start();

        // wait for all threads before reading the final value
        t1.join();
        t2.join();
        t3.join();

        System.out.println("Final counter value: " + counter.getCount());
    }
}