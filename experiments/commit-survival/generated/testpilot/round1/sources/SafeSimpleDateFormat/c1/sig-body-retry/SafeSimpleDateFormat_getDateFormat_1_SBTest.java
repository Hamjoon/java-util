package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.*;
import static org.hamcrest.Matchers.*;

public class SafeSimpleDateFormat_getDateFormat_1_SBTest {

    @Test
    public void testGetDateFormat() throws Exception {
        // -----------------------------------------------------------------
        // 1. Same format string should return the *same* SimpleDateFormat instance
        // -----------------------------------------------------------------
        String fmt1 = "yyyy-MM-dd";
        SimpleDateFormat sdf1a = SafeSimpleDateFormat.getDateFormat(fmt1);
        SimpleDateFormat sdf1b = SafeSimpleDateFormat.getDateFormat(fmt1);

        // reference equality – the cache must return the same object when called
        // from the same thread
        assertSame("Repeated calls with identical format must return the same instance", sdf1a, sdf1b);
        // the pattern stored inside the formatter must match the requested format
        assertEquals("Formatter pattern must match the supplied format", fmt1, sdf1a.toPattern());

        // -----------------------------------------------------------------
        // 2. Different format strings must yield different formatter instances
        // -----------------------------------------------------------------
        String fmt2 = "MM/dd/yyyy";
        SimpleDateFormat sdf2 = SafeSimpleDateFormat.getDateFormat(fmt2);

        assertNotSame("Different format strings must not share the same formatter instance", sdf1a, sdf2);
        assertEquals("Formatter pattern must match the supplied format", fmt2, sdf2.toPattern());

        // -----------------------------------------------------------------
        // 3. Concurrency test – many threads ask for the same format at once.
        //    Each thread should receive a formatter that has the correct pattern.
        //    The implementation may return a distinct instance per thread (e.g. via ThreadLocal),
        //    so we only assert that the pattern is correct and that no call throws.
        // -----------------------------------------------------------------
        final String concurrentFormat = "dd-MMM-yyyy HH:mm:ss";
        int threadCount = 20;
        ExecutorService exec = Executors.newFixedThreadPool(threadCount);
        List<Future<SimpleDateFormat>> futures = new ArrayList<>();

        for (int i = 0; i < threadCount; i++) {
            futures.add(exec.submit(() -> SafeSimpleDateFormat.getDateFormat(concurrentFormat)));
        }

        // collect results and verify pattern
        for (Future<SimpleDateFormat> f : futures) {
            SimpleDateFormat fmt = f.get(); // rethrow any exception
            assertNotNull("Formatter must not be null", fmt);
            assertEquals("Concurrent formatter must have correct pattern", concurrentFormat, fmt.toPattern());
        }

        exec.shutdownNow();
        assertTrue("Executor should terminate promptly", exec.awaitTermination(2, TimeUnit.SECONDS));
    }
}
