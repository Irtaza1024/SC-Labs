// Lab11_Task3.java
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

// Writes items into the shared list and map
class WriterTask implements Runnable {
    private final List<String> list;
    private final Map<String, Integer> map;
    private final int id;

    public WriterTask(List<String> list, Map<String, Integer> map, int id) {
        this.list = list;
        this.map = map;
        this.id = id;
    }

    @Override
    public void run() {
        for (int i = 1; i <= 5; i++) {
            String item = "Writer" + id + "-Item" + i;
            list.add(item);
            map.put(item, i);
            System.out.println("[Write] " + Thread.currentThread().getName() + " added " + item);
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}

// Reads from the shared list and map while writers are still working
class ReaderTask implements Runnable {
    private final List<String> list;
    private final Map<String, Integer> map;

    public ReaderTask(List<String> list, Map<String, Integer> map) {
        this.list = list;
        this.map = map;
    }

    @Override
    public void run() {
        for (int i = 0; i < 5; i++) {
            // iterating is safe: CopyOnWriteArrayList iterates over a snapshot
            int count = 0;
            for (String s : list) {
                count++;
            }
            System.out.println("[Read]  " + Thread.currentThread().getName()
                    + " sees list size = " + count + ", map size = " + map.size());
            try {
                Thread.sleep(80);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}

public class Lab11_Task3 {
    public static void main(String[] args) throws InterruptedException {
        List<String> sharedList = new CopyOnWriteArrayList<>();
        Map<String, Integer> sharedMap = new ConcurrentHashMap<>();

        Thread w1 = new Thread(new WriterTask(sharedList, sharedMap, 1), "Writer-1");
        Thread w2 = new Thread(new WriterTask(sharedList, sharedMap, 2), "Writer-2");
        Thread w3 = new Thread(new WriterTask(sharedList, sharedMap, 3), "Writer-3");
        Thread r1 = new Thread(new ReaderTask(sharedList, sharedMap), "Reader-1");
        Thread r2 = new Thread(new ReaderTask(sharedList, sharedMap), "Reader-2");

        w1.start(); w2.start(); w3.start();
        r1.start(); r2.start();

        w1.join(); w2.join(); w3.join();
        r1.join(); r2.join();

        System.out.println("\nFinal list size: " + sharedList.size() + " (expected 15)");
        System.out.println("Final map size:  " + sharedMap.size() + " (expected 15)");
    }
}