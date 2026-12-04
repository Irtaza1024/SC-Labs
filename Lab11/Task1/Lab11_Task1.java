// Lab11_Task1.java

// Approach 1: extending the Thread class
class NumberThread extends Thread {
    @Override
    public void run() {
        for (int i = 1; i <= 10; i++) {
            System.out.println("[Numbers] " + i);
            try {
                Thread.sleep(100); // small delay so interleaving is visible
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}

// Approach 2: implementing the Runnable interface
class SquareTask implements Runnable {
    @Override
    public void run() {
        for (int i = 1; i <= 10; i++) {
            System.out.println("[Squares] " + i + "^2 = " + (i * i));
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}

public class Lab11_Task1 {
    public static void main(String[] args) throws InterruptedException {
        Thread t1 = new NumberThread();
        Thread t2 = new Thread(new SquareTask());

        t1.start();
        t2.start();

        // wait for both threads to finish
        t1.join();
        t2.join();

        System.out.println("Both threads finished.");
    }
}