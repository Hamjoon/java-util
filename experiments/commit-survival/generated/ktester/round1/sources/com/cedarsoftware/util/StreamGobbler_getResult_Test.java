import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.*;

class StreamGobbler_getResult_Test {

    private InputStream input;

//     private StreamGobbler gobbler;

//     class CustomGobbler extends StreamGobbler {

        CustomGobbler(InputStream in) {
            super(in);
        }

//         @Override
//         public void run() {
//             setResultViaReflection(this, "stream data");
//         }
    }

    /**
     * Simple gobbler that sets the result via reflection.
     */
//     class CustomGobbler extends StreamGobbler {

        CustomGobbler(InputStream in) {
            super(in);
        }

        @Override
        public void run() {
            setResultViaReflection(this, "stream data");
        }
    }

    /**
     * Gobbler that sleeps for a short time before setting the result.
     */
//     class DelayedGobbler extends StreamGobbler {

        private final CountDownLatch startedLatch;

        private final CountDownLatch finishedLatch;

        DelayedGobbler(InputStream in, CountDownLatch startedLatch, CountDownLatch finishedLatch) {
            super(in);
            this.startedLatch = startedLatch;
            this.finishedLatch = finishedLatch;
        }

//         @Override
//         public void run() {
//             try {
//                 // signal that run() has begun
//                 startedLatch.countDown();
//                 // simulate work
//                 Thread.sleep(50);
//                 setResultViaReflection(this, "concurrent");
//             } catch (InterruptedException e) {
//                 Thread.currentThread().interrupt();
//             } finally {
//                 // signal completion
//                 finishedLatch.countDown();
//             }
//         }
    }

    /**
     * Gobbler that throws an IOException which is swallowed.
     */
//     class IOExceptionGobbler extends StreamGobbler {

        IOExceptionGobbler(InputStream in) {
            super(in);
        }

//         @Override
//         public void run() {
//             try {
//                 // Simulate reading and an IOException occurring
//                 throw new IOException("simulated failure");
//             } catch (IOException e) {
//                 // Swallow the exception – the contract of StreamGobbler is to leave _result untouched
//             }
//         }
    }

//     class CustomGobbler extends StreamGobbler {

        CustomGobbler(InputStream in) {
            super(in);
        }

        @Override
        public void run() {
            setResultViaReflection(this, "stream data");
        }
    }

    // Directly set the private field via reflection for realism
    @BeforeEach
    void setupBeforeEach() {
        // The concrete InputStream is created by each test method,
        // because they need different contents.
        // Here we just initialise the fields to a safe default.
        input = null;
        gobbler = null;
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        if (input != null) {
            input.close();
        }
    }

    /* Helper to set the private field `_result` via reflection. */
//     private static void setResultViaReflection(StreamGobbler target, String value) {
//         try {
//             Field f = StreamGobbler.class.getDeclaredField("_result");
//             f.setAccessible(true);
//             f.set(target, value);
//         } catch (ReflectiveOperationException e) {
//             throw new RuntimeException(e);
//         }
//     }

//     @Test
//     void getResultReturnsContentAfterRun() {
//         // GIVEN
//         String expected = "Hello StreamGobbler!";
//         input = new ByteArrayInputStream(expected.getBytes(StandardCharsets.UTF_8));
//         gobbler = new StreamGobbler(input);
//         // WHEN
//         // reads the stream and stores the result
//         gobbler.run();
//         String actual = gobbler.getResult();
//         // THEN
//         assertEquals(expected, actual, "getResult() should return the exact content read from the InputStream after run()");
//     }

//     @Test
//     void getResultIsNullBeforeRun() {
//         // GIVEN
//         String data = "Data that will not be read yet";
//         input = new ByteArrayInputStream(data.getBytes(StandardCharsets.UTF_8));
//         gobbler = new StreamGobbler(input);
//         // WHEN
//         String actual = gobbler.getResult();
//         // THEN
//         assertNull(actual, "getResult() should be null before the gobbler's run() method has been invoked");
//     }

//     @Test
//     void getResultHandlesEmptyStream() {
//         // GIVEN
//         String expected = "";
//         input = new ByteArrayInputStream(expected.getBytes(StandardCharsets.UTF_8));
//         gobbler = new StreamGobbler(input);
//         // WHEN
//         gobbler.run();
//         String actual = gobbler.getResult();
//         // THEN
//         assertEquals(expected, actual, "getResult() should return an empty string when the InputStream contains no data");
//     }

    /* Group: getResult - default state */
//     @Test
//     void getResult_DefaultState_IsNull() {
//         // GIVEN a freshly constructed gobbler (no run, no reflection)
//         gobbler = new StreamGobbler(new ByteArrayInputStream(new byte[0]));
//         // WHEN
//         String actual = gobbler.getResult();
//         // THEN
//         assertNull(actual, "When a newly instantiated StreamGobbler has not been run, getResult() must return null.");
//     }

    /* Group: getResult - after reflective set to non‑null value */
//     @Test
//     void getResult_ReflectiveSet_NonNull() {
//         // GIVEN
//         gobbler = new StreamGobbler(new ByteArrayInputStream(new byte[0]));
//         String expected = "Hello, World!";
//         setResultViaReflection(gobbler, expected);
//         // WHEN
//         String actual = gobbler.getResult();
//         // THEN
//         assertEquals(expected, actual, "After setting the private field _result via reflection, getResult() should return that value.");
//     }

    /* Group: getResult - after reflective set to empty string */
//     @Test
//     void getResult_ReflectiveSet_EmptyString() {
//         // GIVEN
//         gobbler = new StreamGobbler(new ByteArrayInputStream(new byte[0]));
//         setResultViaReflection(gobbler, "");
//         // WHEN
//         String actual = gobbler.getResult();
//         // THEN
//         assertEquals("", actual, "When _result is set to an empty string via reflection, getResult() must return an empty string (not null).");
//     }

    /* Group: getResult - after reflective set to whitespace only */
//     @Test
//     void getResult_ReflectiveSet_WhitespaceOnly() {
//         // GIVEN
//         gobbler = new StreamGobbler(new ByteArrayInputStream(new byte[0]));
//         String whitespace = "   \t\n";
//         setResultViaReflection(gobbler, whitespace);
//         // WHEN
//         String actual = gobbler.getResult();
//         // THEN
//         assertEquals(whitespace, actual, "Whitespace‑only content set via reflection must be returned unchanged by getResult().");
//     }

    /* Group: getResult - after run() populates result */
//     @Test
//     void getResult_AfterCustomRun_PopulatesResult() {
//         // GIVEN a subclass that overrides run()
//         class CustomGobbler extends StreamGobbler {
// 
//             CustomGobbler(InputStream in) {
//                 super(in);
//             }
// 
//             @Override
//             public void run() {
//                 setResultViaReflection(this, "stream data");
//             }
//         }
//         gobbler = new CustomGobbler(new ByteArrayInputStream(new byte[0]));
//         // WHEN
//         gobbler.run();
//         String actual = gobbler.getResult();
//         // THEN
//         assertEquals("stream data", actual, "Custom run() that sets _result should make getResult() return the populated value.");
//     }

    /* Group: getResult - idempotent calls */
//     @Test
//     void getResult_IdempotentMultipleCalls() {
//         // GIVEN
//         gobbler = new StreamGobbler(new ByteArrayInputStream(new byte[0]));
//         setResultViaReflection(gobbler, "repeatable");
//         // WHEN / THEN
//         for (int i = 0; i < 3; i++) {
//             assertEquals("repeatable", gobbler.getResult(), "Each successive call to getResult() must return the same unchanged string.");
//         }
//     }

    /* Group: getResult - concurrent read while run() writes */
    @Test
    void getResult_ConcurrentReadWhileRunWrites() throws Exception {
        // GIVEN a gobbler whose run() sleeps then sets the result
        CountDownLatch started = new CountDownLatch(1);
        CountDownLatch finished = new CountDownLatch(1);
        gobbler = new DelayedGobbler(new ByteArrayInputStream(new byte[0]), started, finished);
        Thread t = new Thread(gobbler);
        t.start();
        // Wait until the background thread has entered run()
        assertTrue(started.await(1, TimeUnit.SECONDS), "Background run() did not start in time");
        // WHILE the background thread is sleeping, repeatedly call getResult()
        String observedDuringRun = null;
        for (int i = 0; i < 5; i++) {
            // may be null or final value
            observedDuringRun = gobbler.getResult();
            Thread.sleep(10);
        }
        // THEN after run() finishes we must see the final value
        assertTrue(finished.await(1, TimeUnit.SECONDS), "Background run() did not finish in time");
        String finalResult = gobbler.getResult();
        assertEquals("concurrent", finalResult, "After the background run() completes, getResult() must return the value set by run().");
        // The intermediate observed value may be null but must never be a corrupted string
        assertTrue((observedDuringRun == null) || "concurrent".equals(observedDuringRun), "Intermediate calls to getResult() should return either null or the final value, never a partial string.");
    }

    /* Group: getResult - after run() that encounters IOException */
    @Test
    void getResult_RunThrowsIOException_LeavesResultNull() {
        // GIVEN a subclass whose run() simulates an IOException before setting result
        gobbler = new IOExceptionGobbler(new ByteArrayInputStream(new byte[0]));
        // WHEN
        // exception is handled internally
        gobbler.run();
        String actual = gobbler.getResult();
        // THEN
        assertNull(actual, "If run() encounters an IOException before assigning _result, getResult() must remain null.");
    }
}