package demo;

import java.time.Instant;
import java.util.concurrent.Semaphore;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * From-scratch demo of the guardrail idea used in KAIROS.
 *
 * This is NOT production code from KAIROS, and it does not call any
 * brokerage API. It only shows the shape of the guardrail:
 * at most 4 broker calls per second, enforced locally, on top of
 * whatever limit the broker itself enforces.
 *
 * Run: javac ApiGatekeeperDemo.java && java demo.ApiGatekeeperDemo
 * (Java 25, no external dependencies)
 */
public class ApiGatekeeperDemo {

    /** Max broker calls allowed per second. */
    private static final int MAX_PER_SECOND = 4;

    private final Semaphore permits = new Semaphore(MAX_PER_SECOND);

    /** Refill permits once a second. */
    public ApiGatekeeperDemo() {
        Executors.newSingleThreadScheduledExecutor().scheduleAtFixedRate(() -> {
            int missing = MAX_PER_SECOND - permits.availablePermits();
            if (missing > 0) {
                permits.release(missing);
            }
        }, 1, 1, TimeUnit.SECONDS);
    }

    /** Acquire one permit before a (mock) broker call. Blocks if the bucket is empty. */
    public void acquire() throws InterruptedException {
        permits.acquire();
    }

    public static void main(String[] args) throws Exception {
        var gatekeeper = new ApiGatekeeperDemo();
        System.out.println("Simulating 10 mock broker calls, max 4/sec:");
        for (int i = 1; i <= 10; i++) {
            gatekeeper.acquire();
            System.out.println(i + "  " + Instant.now() + "  mock call OK");
        }
        System.out.println("Done. First 4 were immediate; the rest waited for refills.");
        System.exit(0);
    }
}
