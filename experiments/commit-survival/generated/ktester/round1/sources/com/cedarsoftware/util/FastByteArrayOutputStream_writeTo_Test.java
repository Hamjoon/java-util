package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.io.IOException;
import java.io.OutputStream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
// allows non‑static @MethodSource methods
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class FastByteArrayOutputStream_writeTo_Test {

    private FastByteArrayOutputStream fastOut;

    @Mock
    private OutputStream mockOut;

    @BeforeEach
    void setupBeforeEach() {
        fastOut = new FastByteArrayOutputStream();
        // Mockito will inject the mockOut field automatically because of @Mock
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to avoid cross‑test contamination
        reset(mockOut);
    }

    /**
     * Parameter source for normal‑write tests.
     *
     * Each element contains:
     *   - a description,
     *   - a {@code Runnable} that populates {@code fastOut},
     *   - the expected byte array after {@code writeTo}.
     */
//     private static Stream<Arguments> normalWriteProvider() {
//         return Stream.of(// Case 1: five bytes written via write(byte[]) + write(int)
//         Arguments.of("Five bytes written via write(byte[]) and write(int)", (Runnable) () -> {
//             // 4 bytes
//             fastOut.write(new byte[] { 10, 20, 30, 40 });
//             // 1 byte
//             fastOut.write(50);
//         }, new byte[] { 10, 20, 30, 40, 50 }), // Case 2: ten sequential bytes written via write(byte[])
//         Arguments.of("Ten bytes written via write(byte[])", (Runnable) () -> {
//             byte[] ten = new byte[10];
//             for (int i = 0; i < ten.length; i++) ten[i] = (byte) i;
//             fastOut.write(ten);
//         }, new byte[] { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 }));
//     }

//     private static Stream<Arguments> emptyBufferProvider() {
//         return Stream.of(// Case 1: never written to
//         Arguments.of("Never written to (count == 0)", (Runnable) () -> {
//             /* no writes */
//         }), // Case 2: written then reset
//         Arguments.of("Written then reset (count == 0 after reset)", (Runnable) () -> {
//             fastOut.write(new byte[] { 1, 2, 3 });
//             fastOut.reset();
//         }));
//     }

    @Test
    void testWriteToWritesExactBytes() throws IOException {
        // given
        byte[] data = "FastByteArray".getBytes();
        // fill the internal buffer
        fastOut.write(data);
        // when
        fastOut.writeTo(mockOut);
        // then
        ArgumentCaptor<byte[]> arrayCaptor = ArgumentCaptor.forClass(byte[].class);
        ArgumentCaptor<Integer> offCaptor = ArgumentCaptor.forClass(Integer.class);
        ArgumentCaptor<Integer> lenCaptor = ArgumentCaptor.forClass(Integer.class);
        verify(mockOut, times(1)).write(arrayCaptor.capture(), offCaptor.capture(), lenCaptor.capture());
        byte[] writtenArray = arrayCaptor.getValue();
        int off = offCaptor.getValue();
        int len = lenCaptor.getValue();
        assertEquals(0, off, "Offset passed to OutputStream.write should be 0");
        assertEquals(data.length, len, "Length passed to OutputStream.write should match data length");
        assertArrayEquals(data, java.util.Arrays.copyOfRange(writtenArray, off, off + len), "The bytes written to the OutputStream must be identical to the data supplied");
    }

    @Test
    void testWriteToPropagatesIOException() throws IOException {
        // given
        byte[] data = "exception".getBytes();
        fastOut.write(data);
        doThrow(new IOException("mocked IO error")).when(mockOut).write(any(byte[].class), anyInt(), anyInt());
        // when / then
        IOException ex = assertThrows(IOException.class, () -> fastOut.writeTo(mockOut), "writeTo should re‑throw IOException from the underlying OutputStream");
        assertEquals("mocked IO error", ex.getMessage());
    }

    @Test
    void testWriteToWithNullOutputStream() {
        // given
        fastOut.write("null".getBytes());
        // when / then
        assertThrows(NullPointerException.class, () -> fastOut.writeTo(null), "Calling writeTo with a null OutputStream should throw NPE");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("normalWriteProvider")
    void testWriteToNormalWrites(String description, Runnable writer, byte[] expected) throws IOException {
        // GIVEN – populate the FastByteArrayOutputStream according to the scenario
        writer.run();
        // WHEN – write to a real ByteArrayOutputStream
        ByteArrayOutputStream target = new ByteArrayOutputStream();
        fastOut.writeTo(target);
        // THEN – the target must contain exactly the expected bytes
        byte[] actual = target.toByteArray();
        assertArrayEquals(expected, actual, () -> "writeTo should forward the exact bytes for scenario: " + description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("emptyBufferProvider")
    void testWriteToEmptyBuffer(String description, Runnable writer) throws IOException {
        // GIVEN
        writer.run();
        // WHEN
        ByteArrayOutputStream target = new ByteArrayOutputStream();
        fastOut.writeTo(target);
        // THEN – the target must remain empty (size 0)
        assertEquals(0, target.size(), () -> "writeTo should produce an empty output for scenario: " + description);
    }

    @Test
    void testWriteToInternalBufferNullThrowsNPE() throws Exception {
        // GIVEN – force the internal buffer to null via reflection.
        // FastByteArrayOutputStream lazily creates the buffer on first write,
        // but we explicitly set it to null to test the edge case.
        Field bufField = FastByteArrayOutputStream.class.getDeclaredField("buf");
        bufField.setAccessible(true);
        bufField.set(fastOut, null);
        // Ensure count is zero (it already is for a fresh instance)
        Field countField = FastByteArrayOutputStream.class.getDeclaredField("count");
        countField.setAccessible(true);
        countField.setInt(fastOut, 0);
        ByteArrayOutputStream target = new ByteArrayOutputStream();
        // WHEN / THEN – a NullPointerException should be thrown because out.write(null,0,0)
        // attempts to dereference the null buffer.
        assertThrows(NullPointerException.class, () -> fastOut.writeTo(target), "When internal buffer is null, writeTo should throw NullPointerException");
    }
}