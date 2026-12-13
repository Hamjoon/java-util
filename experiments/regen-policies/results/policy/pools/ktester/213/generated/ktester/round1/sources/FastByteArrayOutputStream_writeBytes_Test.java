package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class FastByteArrayOutputStream_writeBytes_Test {

    /**
     * The spy instance of the class under test.
     */
    private FastByteArrayOutputStream spyStream;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real instance and wrap it with a Mockito spy so we can verify
        // that writeBytes delegates to the protected write(byte[],int,int) method.
        FastByteArrayOutputStream real = new FastByteArrayOutputStream();
        spyStream = Mockito.spy(real);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy to avoid any unwanted interactions leaking between tests.
        // Mockito automatically clears interactions after each test, but we call
        // reset for explicitness.
        reset(spyStream);
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> normalOperationProvider() {
        return Stream.of(Arguments.of(new byte[] { 72, 101, 108, 108, 111 }, 5, new byte[] { 72, 101, 108, 108, 111 }), Arguments.of(new byte[] { 0, -1, 127, -128 }, 4, new byte[] { 0, -1, 127, -128 }));
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> zeroLengthProvider() {
        return Stream.of(// empty stream, write empty array
        Arguments.of(null, new byte[0], 0, new byte[0]), // pre‑filled stream, then write empty array
        Arguments.of(new byte[] { 1, 2, 3 }, new byte[0], 3, new byte[] { 1, 2, 3 }));
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> largeArrayProvider() {
        byte[] hundred = new byte[100];
        for (int i = 0; i < 100; i++) hundred[i] = (byte) i;
        return Stream.of(Arguments.of(hundred, 100));
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> incrementalExpansionProvider() {
        byte[] first = new byte[30];
        byte[] second = new byte[40];
        for (int i = 0; i < 30; i++) first[i] = (byte) i;
        for (int i = 0; i < 40; i++) second[i] = (byte) (i + 30);
        byte[] expected = new byte[70];
        System.arraycopy(first, 0, expected, 0, 30);
        System.arraycopy(second, 0, expected, 30, 40);
        return Stream.of(Arguments.of(first, second, 70, expected));
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> fullSignedRangeProvider() {
        byte[] all = new byte[256];
        for (int i = 0; i < 256; i++) {
            // wraps around to negative values after 127
            all[i] = (byte) i;
        }
        return Stream.of(Arguments.of(all, 256));
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> veryLargeArrayProvider() {
        int len = 5000;
        byte[] large = new byte[len];
        for (int i = 0; i < len; i++) {
            large[i] = (byte) (i % 256);
        }
        return Stream.of(Arguments.of(large, len));
    }

    @Test
    void writeBytes_delegatesToWrite_withFullArray() throws IOException {
        byte[] data = "Hello World".getBytes();
        // Act
        spyStream.writeBytes(data);
        // Assert – verify that the three‑argument write method was called once
        // with the same array, offset 0 and length equal to the array length.
        verify(spyStream, times(1)).write(data, 0, data.length);
        // Also verify that the data actually ended up in the buffer.
        assertArrayEquals(data, spyStream.toByteArray(), "The internal buffer should contain the written bytes");
    }

    @Test
    void writeBytes_withEmptyArray_leavesStreamUnchanged() throws IOException {
        byte[] empty = new byte[0];
        // Capture size before the call.
        int before = spyStream.size();
        // Act
        spyStream.writeBytes(empty);
        // Verify delegation still occurs (write called with length 0)
        verify(spyStream, times(1)).write(empty, 0, 0);
        // Size must remain unchanged.
        assertEquals(before, spyStream.size(), "Writing an empty array must not change the stream size");
    }

    @Test
    void writeBytes_nullArray_throwsNullPointerException() {
        // The underlying write method in FastByteArrayOutputStream checks for null
        // and throws NPE, so writeBytes should propagate that exception.
        assertThrows(NullPointerException.class, () -> spyStream.writeBytes(null));
        // No interaction with the three‑argument write should have happened.
        verify(spyStream, never()).write(any(), anyInt(), anyInt());
    }

    @Test
    void writeBytes_multipleCalls_accumulatesDataCorrectly() throws IOException {
        byte[] first = "ABC".getBytes();
        byte[] second = "12345".getBytes();
        spyStream.writeBytes(first);
        spyStream.writeBytes(second);
        // Verify each call was delegated correctly.
        verify(spyStream).write(first, 0, first.length);
        verify(spyStream).write(second, 0, second.length);
        // Expected concatenated result.
        byte[] expected = new byte[first.length + second.length];
        System.arraycopy(first, 0, expected, 0, first.length);
        System.arraycopy(second, 0, expected, first.length, second.length);
        assertArrayEquals(expected, spyStream.toByteArray(), "All bytes from successive writeBytes calls must be present in order");
        assertEquals(expected.length, spyStream.size(), "Size must reflect total number of bytes written");
    }

    @ParameterizedTest(name = "writeBytes normal operation – expectedSize={1}")
    @MethodSource("normalOperationProvider")
    void writeBytes_normalOperation(byte[] input, int expectedSize, byte[] expectedContent) throws IOException {
        spyStream.writeBytes(input);
        assertEquals(expectedSize, spyStream.size(), "Stream size should match the number of written bytes");
        assertArrayEquals(expectedContent, spyStream.toByteArray(), "Stream content must match the supplied array");
    }

    @ParameterizedTest(name = "writeBytes zero‑length – preWrite={0}")
    @MethodSource("zeroLengthProvider")
    void writeBytes_zeroLengthArray(byte[] preWrite, byte[] input, int expectedSize, byte[] expectedContent) throws IOException {
        if (preWrite != null && preWrite.length > 0) {
            spyStream.writeBytes(preWrite);
        }
        spyStream.writeBytes(input);
        assertEquals(expectedSize, spyStream.size(), "Size after writing empty array should be unchanged");
        assertArrayEquals(expectedContent, spyStream.toByteArray(), "Content after writing empty array should be unchanged");
    }

    @ParameterizedTest(name = "writeBytes large array (size={1})")
    @MethodSource("largeArrayProvider")
    void writeBytes_largeArray(byte[] input, int expectedSize) throws IOException {
        spyStream.writeBytes(input);
        assertEquals(expectedSize, spyStream.size(), "Size after large write must equal array length");
        assertArrayEquals(input, spyStream.toByteArray(), "All bytes must be retained after buffer expansion");
    }

    @ParameterizedTest(name = "writeBytes incremental expansion – totalSize={2}")
    @MethodSource("incrementalExpansionProvider")
    void writeBytes_incrementalExpansion(byte[] first, byte[] second, int expectedSize, byte[] expectedContent) throws IOException {
        spyStream.writeBytes(first);
        spyStream.writeBytes(second);
        assertEquals(expectedSize, spyStream.size(), "Total size after two writes must be sum of lengths");
        assertArrayEquals(expectedContent, spyStream.toByteArray(), "Content must be concatenation of both writes");
    }

    // -----------------------------------------------------------------
    @Test
    void writeBytes_afterReset_clearsPreviousData() throws IOException {
        // write initial data
        spyStream.writeBytes(new byte[] { 10, 20 });
        // reset the stream
        spyStream.reset();
        // write new data
        spyStream.writeBytes(new byte[] { 30 });
        assertEquals(1, spyStream.size(), "Size after reset and one write must be 1");
        assertArrayEquals(new byte[] { 30 }, spyStream.toByteArray(), "Content after reset must contain only the post‑reset data");
    }

    @ParameterizedTest(name = "writeBytes full signed range – size={1}")
    @MethodSource("fullSignedRangeProvider")
    void writeBytes_fullSignedRange(byte[] input, int expectedSize) throws IOException {
        spyStream.writeBytes(input);
        assertEquals(expectedSize, spyStream.size(), "Size must equal 256 for full signed byte range");
        assertArrayEquals(input, spyStream.toByteArray(), "All signed byte values must be stored correctly");
    }

    // -----------------------------------------------------------------
    @Test
    void writeBytes_originalArrayIsNotRetained() throws IOException {
        byte[] original = new byte[] { 1, 2, 3 };
        spyStream.writeBytes(original);
        // mutate the original after the call
        original[0] = 9;
        original[1] = 9;
        original[2] = 9;
        // stream must still contain the original values
        assertArrayEquals(new byte[] { 1, 2, 3 }, spyStream.toByteArray(), "Stream must not be affected by later modifications of the source array");
        assertEquals(3, spyStream.size());
    }

    @ParameterizedTest(name = "writeBytes very large array – size={1}")
    @MethodSource("veryLargeArrayProvider")
    void writeBytes_veryLargeArray(byte[] input, int expectedSize) throws IOException {
        spyStream.writeBytes(input);
        assertEquals(expectedSize, spyStream.size(), "Size after very large write must match input length");
        assertArrayEquals(input, spyStream.toByteArray(), "All bytes of the very large array must be retained");
    }

    // -----------------------------------------------------------------
    @Test
    void writeBytes_afterClose_throwsIOException() throws IOException {
        // close first
        spyStream.close();
        assertThrows(IOException.class, () -> spyStream.writeBytes(new byte[] { 1, 2, 3 }), "Writing after close must throw IOException");
    }
}