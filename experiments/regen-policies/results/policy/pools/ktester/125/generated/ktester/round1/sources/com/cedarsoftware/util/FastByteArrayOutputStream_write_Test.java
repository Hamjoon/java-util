package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class FastByteArrayOutputStream_write_Test {

    private FastByteArrayOutputStream stream;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for each test to avoid cross‑test interference.
        stream = new FastByteArrayOutputStream();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helpful for tools that track object lifecycle.
        stream = null;
    }

    private static Stream<Arguments> basicWriteProvider() {
        return Stream.of(// 1. Write a single byte to a fresh stream.
        arguments(0x41, (java.util.function.Consumer<FastByteArrayOutputStream>) s -> {
        }, new byte[] { 0x41 }, 1, "single byte on fresh stream"), // 2. Write when buffer already has free space (capacity >=5, size 4).
        arguments(0x7F, (java.util.function.Consumer<FastByteArrayOutputStream>) s -> {
            s.write(0x41);
            s.write(0x42);
            s.write(0x43);
            s.write(0x44);
        }, new byte[] { 0x41, 0x42, 0x43, 0x44, 0x7F }, 5, "write with existing free capacity"), // 3. Write that forces growth (capacity exactly 4, size 4).
        arguments(0x55, (java.util.function.Consumer<FastByteArrayOutputStream>) s -> {
            try {
                Field bufField = FastByteArrayOutputStream.class.getDeclaredField("buf");
                Field countField = FastByteArrayOutputStream.class.getDeclaredField("count");
                bufField.setAccessible(true);
                countField.setAccessible(true);
                byte[] tiny = new byte[4];
                bufField.set(s, tiny);
                countField.setInt(s, 4);
                for (int i = 0; i < 4; i++) {
                    tiny[i] = (byte) (i + 1);
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }, new byte[] { 0x01, 0x02, 0x03, 0x04, 0x55 }, 5, "write that triggers ensureCapacity"), // 4. Write an int larger than 255 – low‑order byte should be stored.
        // 0x12C -> low byte 0x2C
        arguments(300, (java.util.function.Consumer<FastByteArrayOutputStream>) s -> {
        }, new byte[] { 0x2C }, 1, "truncation of value >255"), // 5. Write a negative int – should become 0xFF.
        arguments(-1, (java.util.function.Consumer<FastByteArrayOutputStream>) s -> {
        }, new byte[] { (byte) 0xFF }, 1, "negative value handling"));
    }

    private static Stream<Arguments> edgeWriteProvider() {
        return Stream.of(// 0. Write zero.
        arguments(0, (java.util.function.Consumer<FastByteArrayOutputStream>) s -> {
        }, new byte[] { 0x00 }, 1, (java.util.function.Consumer<FastByteArrayOutputStream>) s -> {
        }, "write zero value"), // 1. Integer.MAX_VALUE -> low byte 0xFF
        arguments(Integer.MAX_VALUE, (java.util.function.Consumer<FastByteArrayOutputStream>) s -> {
        }, new byte[] { (byte) 0xFF }, 1, (java.util.function.Consumer<FastByteArrayOutputStream>) s -> {
        }, "write Integer.MAX_VALUE"), // 2. Integer.MIN_VALUE -> low byte 0x00
        arguments(Integer.MIN_VALUE, (java.util.function.Consumer<FastByteArrayOutputStream>) s -> {
        }, new byte[] { 0x00 }, 1, (java.util.function.Consumer<FastByteArrayOutputStream>) s -> {
        }, "write Integer.MIN_VALUE"), // 3. 256 -> wraps to 0x00
        arguments(256, (java.util.function.Consumer<FastByteArrayOutputStream>) s -> {
        }, new byte[] { 0x00 }, 1, (java.util.function.Consumer<FastByteArrayOutputStream>) s -> {
        }, "write 256 (overflow to zero)"), // 4. -256 -> wraps to 0x00
        arguments(-256, (java.util.function.Consumer<FastByteArrayOutputStream>) s -> {
        }, new byte[] { 0x00 }, 1, (java.util.function.Consumer<FastByteArrayOutputStream>) s -> {
        }, "write -256 (negative overflow to zero)"), // 5. 0xAA -> typical positive byte
        arguments(0xAA, (java.util.function.Consumer<FastByteArrayOutputStream>) s -> {
        }, new byte[] { (byte) 0xAA }, 1, (java.util.function.Consumer<FastByteArrayOutputStream>) s -> {
        }, "write typical positive byte 0xAA"), // 6. 0x55 -> another positive byte
        arguments(0x55, (java.util.function.Consumer<FastByteArrayOutputStream>) s -> {
        }, new byte[] { (byte) 0x55 }, 1, (java.util.function.Consumer<FastByteArrayOutputStream>) s -> {
        }, "write typical positive byte 0x55"), // 7. Write the same byte ten times.
        arguments(0x41, (java.util.function.Consumer<FastByteArrayOutputStream>) s -> {
        }, generateSequentialBytes(0x41, 10), 10, (java.util.function.Consumer<FastByteArrayOutputStream>) s -> {
        }, "write same byte ten times"), // 8. Write 255 consecutive bytes 0x01‑0xFF.
        // dummy value – actual writes performed in preSetup
        arguments(0x01, (java.util.function.Consumer<FastByteArrayOutputStream>) s -> {
            for (int i = 1; i <= 0xFF; i++) {
                s.write(i);
            }
        }, // Write 0x01 through 0xFF
        generateSequentialBytes(0x01, 255), 255, (java.util.function.Consumer<FastByteArrayOutputStream>) s -> {
        }, "write 255 consecutive bytes 0x01‑0xFF"), // 9. Reset after several writes then write new byte.
        arguments(0x77, (java.util.function.Consumer<FastByteArrayOutputStream>) s -> {
            s.write(0x11);
            s.write(0x22);
            s.write(0x33);
            s.reset();
        }, new byte[] { (byte) 0x77 }, 1, (java.util.function.Consumer<FastByteArrayOutputStream>) s -> {
        }, "reset clears previous data before new write"), // 10. Close then write – close is a no‑op.
        arguments(0x99, (java.util.function.Consumer<FastByteArrayOutputStream>) s -> {
            try {
                s.close();
            } catch (Exception ignored) {
            }
        }, new byte[] { (byte) 0x99 }, 1, (java.util.function.Consumer<FastByteArrayOutputStream>) s -> {
        }, "write after close (no‑op close)"));
    }

    /**
     * Helper to generate a byte array of sequential values starting from {@code start} (inclusive)
     */
    private static byte[] generateSequentialBytes(int start, int count) {
        byte[] arr = new byte[count];
        for (int i = 0; i < count; i++) {
            arr[i] = (byte) (start + i);
        }
        return arr;
    }

    @Test
    void writeSingleByte_IncrementsSizeAndStoresValue() {
        // ASCII 'A'
        int value = 65;
        stream.write(value);
        assertEquals(1, stream.size(), "Size should be 1 after writing a single byte");
        assertArrayEquals(new byte[] { (byte) value }, stream.toByteArray(), "Buffer should contain the written byte");
    }

    @Test
    void writeMultipleBytes_ExpandsBufferWhenNeeded() {
        FastByteArrayOutputStream small = new FastByteArrayOutputStream(2);
        byte[] data = new byte[] { 0x41, 0x42, 0x43 };
        for (byte b : data) {
            small.write(b);
        }
        assertEquals(3, small.size(), "Size should reflect three written bytes");
        assertArrayEquals(data, small.toByteArray(), "All bytes should be present in the correct order after expansion");
    }

    @Test
    void writeTruncatesHigherOrderBits() {
        // low‑order byte is 0x34
        int value = 0x1234;
        stream.write(value);
        assertEquals(1, stream.size(), "Size should be 1 after writing one int");
        assertArrayEquals(new byte[] { (byte) 0x34 }, stream.toByteArray(), "Only the low‑order byte should be stored");
    }

    @Test
    void writeDoesNotThrowException() {
        int value = 0;
        assertDoesNotThrow(() -> stream.write(value), "write(int) should not throw any exception for a valid byte value");
    }

    @Test
    void writeAfterResetWorksCorrectly() {
        stream.write(0x55);
        stream.reset();
        stream.write(0x66);
        assertEquals(1, stream.size(), "Size should be 1 after reset and a new write");
        assertArrayEquals(new byte[] { (byte) 0x66 }, stream.toByteArray(), "Buffer should contain only the byte written after reset");
    }

    /**
     * Parameterized test covering the basic write scenarios:
     * <ul>
     *   <li>single write to a fresh stream</li>
     *   <li>write when space is already available</li>
     *   <li>write that forces a buffer growth</li>
     *   <li>truncation of values larger than a byte</li>
     *   <li>handling of negative values (two's‑complement)</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("basicWriteProvider")
    void writeBasicFunctionality(int b, java.util.function.Consumer<FastByteArrayOutputStream> preSetup, byte[] expected, int expectedSize, String description) {
        preSetup.accept(stream);
        stream.write(b);
        assertEquals(expectedSize, stream.size(), "Size mismatch after write: " + description);
        assertArrayEquals(expected, stream.toByteArray(), "Buffer content mismatch: " + description);
    }

    /**
     * Parameterized test covering edge‑case writes, repeated writes,
     * reset behaviour, and close‑no‑op semantics.
     */
    @ParameterizedTest(name = "{index}: {5}")
    @MethodSource("edgeWriteProvider")
    void writeEdgeCases(int b, java.util.function.Consumer<FastByteArrayOutputStream> preSetup, byte[] expected, int expectedSize, java.util.function.Consumer<FastByteArrayOutputStream> postSetup, String description) {
        preSetup.accept(stream);
        stream.write(b);
        postSetup.accept(stream);
        assertEquals(expectedSize, stream.size(), "Size mismatch: " + description);
        assertArrayEquals(expected, stream.toByteArray(), "Buffer content mismatch: " + description);
    }

    /**
     * Simulates integer overflow on the internal {@code count} field.
     * The subsequent call to {@code ensureCapacity(count + 1)} should receive
     * a negative value and the implementation is expected to throw a
     * {@link IllegalArgumentException} (or any {@link RuntimeException}).
     */
    @Test
    void writeThrowsWhenCountOverflows() throws Exception {
        Field countField = FastByteArrayOutputStream.class.getDeclaredField("count");
        countField.setAccessible(true);
        countField.setInt(stream, Integer.MAX_VALUE);
        assertThrows(RuntimeException.class, () -> stream.write(0), "Expected a runtime exception when count overflows causing negative minCapacity");
    }

    /**
     * Forces the internal buffer length to be close to the maximum allowed array size.
     * A subsequent write triggers a growth beyond the limit, which should result in
     * an {@link OutOfMemoryError}. The test catches the error to confirm the behaviour
     * without crashing the test runner.
     */
    @Test
    void writeThrowsOutOfMemoryErrorWhenBufferCannotGrow() throws Exception {
        int nearMax = Integer.MAX_VALUE - 8;
        Field bufField = FastByteArrayOutputStream.class.getDeclaredField("buf");
        Field countField = FastByteArrayOutputStream.class.getDeclaredField("count");
        bufField.setAccessible(true);
        countField.setAccessible(true);
        try {
            byte[] huge = new byte[nearMax];
            bufField.set(stream, huge);
            countField.setInt(stream, nearMax);
        } catch (OutOfMemoryError e) {
            Assumptions.assumeTrue(false, "Cannot allocate near‑max array on this JVM – test skipped");
            return;
        }
        assertThrows(OutOfMemoryError.class, () -> stream.write(0x01), "Expected OutOfMemoryError when buffer growth exceeds JVM limits");
    }
}
