import java.util.concurrent.atomic.AtomicInteger;

public class ProducerConsumerTask {

    public static void main(String[] args) throws InterruptedException {
        int producerCount = 5;
        int consumerCount = 2;
        int messagesToRead = 100;
        int bufferCapacity = 20;

        CircularBuffer<String> firstBuffer =
                new CircularBuffer<>(bufferCapacity);
        CircularBuffer<String> secondBuffer =
                new CircularBuffer<>(bufferCapacity);

        AtomicInteger messageCounter = new AtomicInteger(1);

        for (int i = 1; i <= producerCount; i++) {
            int producerId = i;

            Thread producer = new Thread(() -> {
                while (true) {
                    int messageNumber = messageCounter.getAndIncrement();

                    String message = "Потік № " + producerId
                            + " згенерував повідомлення " + messageNumber;

                    try {
                        firstBuffer.put(message);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
            });

            producer.setDaemon(true);
            producer.start();
        }

        for (int i = 1; i <= consumerCount; i++) {
            int consumerId = i;

            Thread consumer = new Thread(() -> {
                while (true) {
                    try {
                        String generatedMessage = firstBuffer.take();

                        String messageNumber = generatedMessage.substring(
                                generatedMessage.lastIndexOf(' ') + 1
                        );

                        String transferredMessage = "Потік № " + consumerId
                                + " переклав повідомлення " + messageNumber;

                        secondBuffer.put(transferredMessage);

                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
            });

            consumer.setDaemon(true);
            consumer.start();
        }

        System.out.println("========== ВИРОБНИКИ ТА СПОЖИВАЧІ ==========");
        System.out.println("ПОТОКИ-ВИРОБНИКИ: " + producerCount);
        System.out.println("ПОТОКИ-СПОЖИВАЧІ: " + consumerCount);
        System.out.println("ОТРИМАНІ ПОВІДОМЛЕННЯ:");

        for (int i = 0; i < messagesToRead; i++) {
            System.out.println(secondBuffer.take());
        }

        System.out.println("ЗАГАЛЬНА КІЛЬКІСТЬ ПОВІДОМЛЕНЬ: "
                + messagesToRead);
    }

    private static class CircularBuffer<T> {

        private static class Node<E> {
            private E value;
            private Node<E> next;
        }

        private Node<T> head;
        private Node<T> tail;

        private CircularBuffer(int capacity) {
            if (capacity < 1) {
                throw new IllegalArgumentException();
            }

            Node<T> first = new Node<>();
            Node<T> previous = first;

            for (int i = 0; i < capacity; i++) {
                Node<T> next = new Node<>();
                previous.next = next;
                previous = next;
            }

            previous.next = first;

            head = first;
            tail = first;
        }

        public synchronized void put(T value)
                throws InterruptedException {

            while (tail.next == head) {
                wait();
            }

            tail.value = value;
            tail = tail.next;

            notifyAll();
        }

        public synchronized T take()
                throws InterruptedException {

            while (head == tail) {
                wait();
            }

            T value = head.value;
            head.value = null;
            head = head.next;

            notifyAll();

            return value;
        }
    }
}