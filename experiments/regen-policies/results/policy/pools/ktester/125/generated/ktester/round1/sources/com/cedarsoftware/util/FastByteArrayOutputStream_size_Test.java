package com.cedarsoftware.util;

import java.io.IOException;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class FastByteArrayOutputStream_size_Test {

    private static Stream<Arguments> constructorProvider() {
        // null → default constructor, any positive integer → capacity constructor
        return Stream.of(// default constructor
        arguments((Integer) null, 0), // constructor with initial capacity
        arguments(128, 0), // edge case: tiny capacity
        arguments(1, 0), // larger capacity
        arguments(1024, 0));
    }

    private static Stream<Arguments> singleByteWriteProvider() {
        // Test a few different byte values, including negative (signed) values.
        return Stream.of(arguments(0x00, 1), arguments(0x7F, 1), // -128 when cast to byte, but write(int) uses low 8 bits
        arguments(0x80, 1), // -1 when cast to byte
        arguments(0xFF, 1));
    }

    @Test
    void size_isZeroImmediatelyAfterDefaultConstruction() {
        // given
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        // then
        assertEquals(0, stream.size(), "A newly constructed stream should report size 0");
    }

    @Test
    void size_isZeroImmediatelyAfterConstructionWithInitialCapacity() {
        // given
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream(128);
        // then
        assertEquals(0, stream.size(), "A newly constructed stream (with capacity) should report size 0");
    }

    @Test
    void size_incrementsWhenWritingSingleBytes() throws IOException {
        // given
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        // when
        stream.write(1);
        stream.write(2);
        stream.write(3);
        // then
        assertEquals(3, stream.size(), "Size should equal the number of bytes written via write(int)");
    }

    @Test
    void size_reflectsBytesWrittenViaByteArrayWrite() throws IOException {
        // given
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        byte[] data = "abcdef".getBytes();
        // when
        stream.write(data, 0, data.length);
        // then
        assertEquals(data.length, stream.size(), "Size should equal the length of the byte array written");
    }

    @Test
    void size_updatesCorrectlyWhenUsingWriteWithOffsetAndLength() throws IOException {
        // given
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        // 10 bytes
        byte[] data = "HelloWorld".getBytes();
        // when: write only the middle 5 bytes ("loWor")
        stream.write(data, 3, 5);
        // then
        assertEquals(5, stream.size(), "Size should equal the number of bytes written via write(byte[], off, len)");
        assertArrayEquals("loWor".getBytes(), stream.toByteArray(), "The internal buffer should contain exactly the bytes written");
    }

    @Test
    void size_resetsToZeroAfterReset() throws IOException {
        // given
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        stream.write("some data".getBytes());
        // precondition
        assertTrue(stream.size() > 0, "Precondition failed – stream should contain data before reset");
        // when
        stream.reset();
        // then
        assertEquals(0, stream.size(), "After reset() the size must be zero");
    }

    @Test
    void size_isConsistentAfterMultipleWritesAndResets() throws IOException {
        // given
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        // first batch
        stream.write("first".getBytes());
        assertEquals(5, stream.size());
        // second batch
        stream.write("second".getBytes());
        assertEquals(11, stream.size());
        // reset
        stream.reset();
        assertEquals(0, stream.size());
        // third batch
        stream.write("third".getBytes());
        assertEquals(5, stream.size());
    }

    @Test
    void size_doesNotChangeWhenCallingToStringOrToByteArray() throws IOException {
        // given
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        byte[] payload = "payload".getBytes();
        stream.write(payload);
        int sizeBefore = stream.size();
        // when
        String asString = stream.toString();
        byte[] asArray = stream.toByteArray();
        // then
        assertEquals(sizeBefore, stream.size(), "Calling toString() or toByteArray() must not alter the size");
        assertEquals("payload", asString);
        assertArrayEquals(payload, asArray);
    }

    @Test
    void size_isZeroAfterClose() throws IOException {
        // given
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        stream.write("data".getBytes());
        // when
        stream.close();
        // then
        // The contract of ByteArrayOutputStream (and thus this class) does not reset size on close,
        // but we verify that close does not throw and size remains unchanged.
        assertEquals(4, stream.size(), "Close should not modify the size; it simply releases resources");
    }

    /**
     * Verify that any constructor (default or with initial capacity) creates a stream
     * whose size is initially zero.
     */
    @ParameterizedTest(name = "Constructor with capacity={0} → expected size={1}")
    @MethodSource("constructorProvider")
    void size_isZeroImmediatelyAfterConstruction(Integer capacity, int expectedSize) {
        FastByteArrayOutputStream stream;
        if (capacity == null) {
            // default constructor
            stream = new FastByteArrayOutputStream();
        } else {
            // capacity‑aware constructor
            stream = new FastByteArrayOutputStream(capacity);
        }
        assertEquals(expectedSize, stream.size(), "A newly constructed stream should report size 0 regardless of initial capacity");
    }

    /**
     * Verify that writing a single byte using {@code write(int)} increments the size to 1.
     */
    @ParameterizedTest(name = "Write single byte value={0} → expected size={1}")
    @MethodSource("singleByteWriteProvider")
    void size_afterSingleByteWrite(int byteValue, int expectedSize) throws IOException {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        stream.write(byteValue);
        assertEquals(expectedSize, stream.size(), "After writing exactly one byte, size() must return 1");
    }
}