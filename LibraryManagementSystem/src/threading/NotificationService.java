package threading;

import interfaces.Notifiable;
import model.Member;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class NotificationService {
    private final BlockingQueue<NotificationTask> notificationQueue;
    private final ExecutorService executorService;
    private volatile boolean running;

    private static NotificationService instance;

    private NotificationService() {
        this.notificationQueue = new LinkedBlockingQueue<>();
        this.executorService = Executors.newFixedThreadPool(3);
        this.running = true;
        startNotificationProcessor();
    }

    public static synchronized NotificationService getInstance() {
        if (instance == null) {
            instance = new NotificationService();
        }
        return instance;
    }

    public void sendNotification(Notifiable notifiable, String message) {
        if (running) {
            notificationQueue.offer(new NotificationTask(notifiable, message));
        }
    }

    public void sendBulkNotifications(List<Member> members, String message) {
        for (Member member : members) {
            sendNotification(member, message);
        }
    }

    private void startNotificationProcessor() {
        Thread processorThread = new Thread(() -> {
            while (running || !notificationQueue.isEmpty()) {
                try {
                    NotificationTask task = notificationQueue.take();
                    executorService.submit(task);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });
        processorThread.setDaemon(true);
        processorThread.start();
    }

    public void shutdown() {
        running = false;
        executorService.shutdown();
    }

    private static class NotificationTask implements Runnable {
        private final Notifiable notifiable;
        private final String message;

        public NotificationTask(Notifiable notifiable, String message) {
            this.notifiable = notifiable;
            this.message = message;
        }

        @Override
        public void run() {
            try {
                // Simulate notification processing time
                Thread.sleep(100);
                notifiable.sendNotification(message);
                System.out.println("Notification sent: " + message);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}