package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class FastByteArrayOutputStream_toString_Test {

    private FastByteArrayOutputStream outputStream;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to guarantee isolation.
        outputStream = new FastByteArrayOutputStream();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helps the GC in large test suites.
        outputStream = null;
    }

    /**
     * Sets a private field on the given target object via reflection.
     *
     * @param target    the object whose field should be modified
     * @param fieldName the name of the private field
     * @param value     the new value to assign
     * @throws Exception if reflection fails
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    @Test
    void toString_EmptyStream_ReturnsEmptyString() {
        assertEquals("", outputStream.toString(), "toString() on a newly created stream should return an empty string");
    }

    @Test
    void toString_SimpleAsciiString_ReturnsExactString() throws IOException {
        String expected = "Hello";
        outputStream.write(expected.getBytes(StandardCharsets.UTF_8));
        assertEquals(expected, outputStream.toString(), "toString() should return the exact ASCII content that was written");
    }

    @Test
    void toString_MultipleWrites_ConcatenatesCorrectly() throws IOException {
        String part1 = "Hello";
        String part2 = "World";
        outputStream.write(part1.getBytes(StandardCharsets.UTF_8));
        outputStream.write(part2.getBytes(StandardCharsets.UTF_8));
        assertEquals(part1 + part2, outputStream.toString(), "toString() should reflect the concatenation of successive writes");
    }

    @Test
    void toString_AfterReset_ReturnsEmptyString() throws IOException {
        outputStream.write("Data".getBytes(StandardCharsets.UTF_8));
        // clear the buffer
        outputStream.reset();
        assertEquals("", outputStream.toString(), "After reset() the stream should behave as empty");
    }

    @Test
    void toString_UnicodeCharacters_ReturnsExactString() throws IOException {
        // Japanese greeting "こんにちは" (Konnichiwa)
        String expected = "こんにちは";
        byte[] bytes = expected.getBytes(StandardCharsets.UTF_8);
        outputStream.write(bytes);
        assertEquals(expected, outputStream.toString(), "toString() must correctly handle UTF‑8 multi‑byte characters");
    }

    @Test
    void toString_PartialArrayWrite_ReturnsCorrectSlice() throws IOException {
        byte[] data = "ABCDEFG".getBytes(StandardCharsets.UTF_8);
        // Write only the middle three characters: "CDE"
        outputStream.write(data, 2, 3);
        assertEquals("CDE", outputStream.toString(), "toString() should reflect the exact slice written via write(byte[], int, int)");
    }

    @Test
    void toString_WriteWithOffsetAndLength_ReturnsSlicedString() throws IOException {
        // array {97,98,99,100,101} == "abcde"
        byte[] data = "abcde".getBytes(StandardCharsets.UTF_8);
        // write from offset 1, length 4 => "bcde"
        outputStream.write(data, 1, 4);
        assertEquals("bcde", outputStream.toString(), "write(byte[], off, len) should produce the expected slice");
    }

    @Test
    void toString_WriteIncludingNullByte_PreservesNullCharacter() throws IOException {
        // "ab", null byte, "cd"
        byte[] data = new byte[] { 'a', 'b', 0, 'c', 'd' };
        outputStream.write(data);
        // The resulting Java String will contain the '\u0000' character.
        assertEquals("ab\u0000cd", outputStream.toString(), "toString() must preserve embedded null bytes");
    }

    @Test
    void toString_LargeData_ExceedsInitialBuffer() throws IOException {
        // Write 1000 'A' characters – this forces the internal buffer to grow.
        byte[] manyAs = new byte[1000];
        java.util.Arrays.fill(manyAs, (byte) 'A');
        outputStream.write(manyAs);
        assertEquals(1000, outputStream.size(), "size() should report the number of written bytes");
        assertEquals("A".repeat(1000), outputStream.toString(), "toString() must return a string consisting of 1000 'A's");
    }

    @Test
    void toString_NullBuffer_ThrowsNullPointerException() throws Exception {
        // Force the internal buffer to null via reflection.
        setPrivateField(outputStream, "buf", null);
        assertThrows(NullPointerException.class, () -> outputStream.toString(), "If internal buffer is null, toString() should throw NullPointerException");
    }

    @Test
    void toString_NegativeCount_ThrowsIndexOutOfBoundsException() throws Exception {
        // Set count to a negative value.
        setPrivateField(outputStream, "count", -1);
        // Ensure buf is non‑null to isolate the count problem.
        setPrivateField(outputStream, "buf", new byte[10]);
        assertThrows(IndexOutOfBoundsException.class, () -> outputStream.toString(), "Negative count should cause IndexOutOfBoundsException");
    }

    @Test
    void toString_CountGreaterThanBufferLength_ThrowsIndexOutOfBoundsException() throws Exception {
        // buf length = 10, count = 15
        setPrivateField(outputStream, "buf", new byte[10]);
        setPrivateField(outputStream, "count", 15);
        assertThrows(IndexOutOfBoundsException.class, () -> outputStream.toString(), "count > buf.length should cause IndexOutOfBoundsException");
    }
}
