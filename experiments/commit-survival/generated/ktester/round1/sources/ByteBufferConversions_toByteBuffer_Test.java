package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.ByteBuffer;
import java.nio.ReadOnlyBufferException;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.CharBuffer;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ByteBufferConversions_toByteBuffer_Test {

    /**
     * A mock Converter – the implementation of {@code toByteBuffer} does not use it,
     *  but the signature requires it.
     */
    @Mock
    private Converter mockConverter;

    @Test
    void toByteBuffer_ReturnsReadOnlyBufferWithSameContentAndState() {
        // GIVEN: a writable ByteBuffer with known content and a specific position/limit
        byte[] data = { 0, 1, 2, 3, 4, 5 };
        ByteBuffer original = ByteBuffer.wrap(data);
        original.position(2);
        // slice of the buffer: bytes 2,3,4
        original.limit(5);
        // WHEN: the conversion method is invoked
        ByteBuffer result = ByteBufferConversions.toByteBuffer(original, mockConverter);
        // THEN: the returned buffer is read‑only
        assertTrue(result.isReadOnly(), "Resulting ByteBuffer should be read‑only");
        // AND: it shares the same underlying data (capacity, limit, position)
        assertEquals(original.capacity(), result.capacity(), "Capacity must be identical");
        assertEquals(original.limit(), result.limit(), "Limit must be identical");
        assertEquals(original.position(), result.position(), "Position must be identical");
        // AND: attempting to modify the read‑only buffer throws ReadOnlyBufferException
        assertThrows(ReadOnlyBufferException.class, () -> result.put((byte) 9));
    }

    @Test
    void toByteBuffer_DoesNotAlterOriginalBufferState() {
        // GIVEN: a writable ByteBuffer with a specific state
        ByteBuffer original = ByteBuffer.allocate(10);
        original.position(3);
        original.limit(8);
        original.mark();
        // Capture state before conversion
        int originalPos = original.position();
        int originalLim = original.limit();
        int originalCap = original.capacity();
        // WHEN: conversion is performed
        ByteBuffer result = ByteBufferConversions.toByteBuffer(original, mockConverter);
        // THEN: original buffer's state remains unchanged
        assertEquals(originalPos, original.position(), "Original position should stay unchanged");
        assertEquals(originalLim, original.limit(), "Original limit should stay unchanged");
        assertEquals(originalCap, original.capacity(), "Original capacity should stay unchanged");
        // Also ensure the original is still writable
        assertDoesNotThrow(() -> original.put((byte) 7));
    }

    @Test
    void toByteBuffer_WithNonByteBufferArgument_ThrowsClassCastException() {
        // GIVEN: an object that is not a ByteBuffer
        Object notABuffer = "I am not a ByteBuffer";
        // WHEN / THEN: invoking the method results in ClassCastException
        assertThrows(ClassCastException.class, () -> ByteBufferConversions.toByteBuffer(notABuffer, mockConverter));
    }

    @Test
    void toByteBuffer_ValidWritableBuffer_ReturnsReadOnlyWithSameContent() {
        // GIVEN: a normal writable ByteBuffer
        ByteBuffer original = ByteBuffer.wrap(new byte[] { 10, 20, 30 });
        // WHEN
        ByteBuffer result = ByteBufferConversions.toByteBuffer(original, null);
        // THEN
        assertTrue(result.isReadOnly(), "Result must be read‑only");
        assertEquals(0, result.position());
        assertEquals(3, result.limit());
        assertArrayEquals(new byte[] { 10, 20, 30 }, new byte[] { result.get(0), result.get(1), result.get(2) }, "Remaining bytes must match original content");
        assertThrows(ReadOnlyBufferException.class, () -> result.put((byte) 99));
    }

    @Test
    void toByteBuffer_BufferWithMark_PreservesMark() {
        // GIVEN: a buffer with position, limit and a mark set at position 1
        ByteBuffer original = ByteBuffer.allocate(5);
        original.put(new byte[] { 5, 4, 3, 2, 1 });
        original.position(1);
        original.limit(4);
        // mark at position 1
        original.mark();
        // WHEN
        ByteBuffer result = ByteBufferConversions.toByteBuffer(original, null);
        // THEN: position, limit are preserved
        assertEquals(1, result.position());
        assertEquals(4, result.limit());
        // Verify that the mark is also preserved: move position and reset
        result.position(2);
        // should bring position back to 1
        result.reset();
        assertEquals(1, result.position(), "Mark should be preserved after conversion");
        // Verify content
        assertArrayEquals(new byte[] { 4, 3, 2 }, new byte[] { result.get(1), result.get(2), result.get(3) }, "Remaining bytes must be [4,3,2]");
        assertTrue(result.isReadOnly());
    }

    @Test
    void toByteBuffer_AlreadyReadOnlyBuffer_ReturnsAnotherReadOnlyBuffer() {
        // GIVEN: an already read‑only buffer
        ByteBuffer readOnly = ByteBuffer.wrap(new byte[] { 7, 8, 9 }).asReadOnlyBuffer();
        // WHEN
        ByteBuffer result = ByteBufferConversions.toByteBuffer(readOnly, null);
        // THEN
        assertTrue(result.isReadOnly(), "Result must be read‑only");
        assertEquals(readOnly.position(), result.position());
        assertEquals(readOnly.limit(), result.limit());
        assertEquals(readOnly.capacity(), result.capacity());
        // Content equality
        assertArrayEquals(new byte[] { 7, 8, 9 }, new byte[] { result.get(0), result.get(1), result.get(2) }, "Content must be identical");
    }

    @Test
    void toByteBuffer_SharedUnderlyingArray_ReflectsChangesInOriginal() {
        // GIVEN: a writable buffer
        ByteBuffer original = ByteBuffer.wrap(new byte[] { 1, 2, 3 });
        // WHEN: conversion
        ByteBuffer result = ByteBufferConversions.toByteBuffer(original, null);
        // THEN: modify original and see the change through the read‑only view
        original.put(0, (byte) 99);
        assertEquals(99, result.get(0), "Read‑only buffer must reflect modifications to the original");
    }

    @Test
    void toByteBuffer_NullFromArgument_ThrowsNullPointerException() {
        // GIVEN: null source
        Object from = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ByteBufferConversions.toByteBuffer(from, null));
    }

    @Test
    void toByteBuffer_DirectByteBuffer_IsReadOnlyAndSharesData() {
        // GIVEN: a direct buffer with data
        ByteBuffer direct = ByteBuffer.allocateDirect(4);
        direct.put(new byte[] { 11, 22, 33, 44 });
        // position = 0, limit = 4
        direct.flip();
        // WHEN
        ByteBuffer result = ByteBufferConversions.toByteBuffer(direct, null);
        // THEN
        assertTrue(result.isReadOnly(), "Result must be read‑only");
        assertEquals(0, result.position());
        assertEquals(4, result.limit());
        assertArrayEquals(new byte[] { 11, 22, 33, 44 }, new byte[] { result.get(0), result.get(1), result.get(2), result.get(3) }, "Content must match original direct buffer");
        assertThrows(ReadOnlyBufferException.class, () -> result.put((byte) 0));
        // Verify shared underlying data
        direct.put(0, (byte) 99);
        assertEquals(99, result.get(0), "Read‑only view must reflect changes to the direct buffer");
    }

    @Test
    void toByteBuffer_EmptyBuffer_ReturnsReadOnlyEmptyBuffer() {
        // GIVEN: an empty (capacity 0) buffer
        ByteBuffer empty = ByteBuffer.allocate(0);
        // WHEN
        ByteBuffer result = ByteBufferConversions.toByteBuffer(empty, null);
        // THEN
        assertTrue(result.isReadOnly(), "Result must be read‑only");
        assertEquals(0, result.capacity());
        assertEquals(0, result.position());
        assertEquals(0, result.limit());
        assertThrows(ReadOnlyBufferException.class, () -> result.put((byte) 1));
    }

    @Test
    void toByteBuffer_SlicedBuffer_PreservesSliceView() {
        // GIVEN: a sliced buffer (original position 1, limit 4 => slice of length 3)
        ByteBuffer original = ByteBuffer.wrap(new byte[] { 5, 6, 7, 8, 9 });
        original.position(1);
        original.limit(4);
        // position 0, limit 3, backing array offset 1
        ByteBuffer slice = original.slice();
        // WHEN
        ByteBuffer result = ByteBufferConversions.toByteBuffer(slice, null);
        // THEN
        assertTrue(result.isReadOnly(), "Result must be read‑only");
        assertEquals(0, result.position());
        assertEquals(3, result.limit());
        assertArrayEquals(new byte[] { 6, 7, 8 }, new byte[] { result.get(0), result.get(1), result.get(2) }, "Slice content must be preserved");
        // Modifying original after conversion should be visible
        // index 2 of original = byte 7
        original.put(2, (byte) 99);
        assertEquals(99, result.get(1), "Read‑only slice must reflect changes to the original buffer");
    }

    @Test
    void toByteBuffer_DuplicateBuffer_PreservesState() {
        // GIVEN: a buffer duplicated after setting position
        ByteBuffer original = ByteBuffer.wrap(new byte[] { 9, 8, 7, 6 });
        original.position(2);
        // shares content, same position/limit
        ByteBuffer dup = original.duplicate();
        // WHEN
        ByteBuffer result = ByteBufferConversions.toByteBuffer(dup, null);
        // THEN
        assertTrue(result.isReadOnly(), "Result must be read‑only");
        assertEquals(2, result.position());
        assertEquals(4, result.limit());
        assertArrayEquals(new byte[] { 7, 6 }, new byte[] { result.get(2), result.get(3) }, "Remaining bytes must be [7,6]");
        assertThrows(ReadOnlyBufferException.class, () -> result.put((byte) 0));
    }

    @Test
    void toByteBuffer_ConverterArgumentIsIgnored_NoInteractionWithMock() {
        // GIVEN: a non‑null dummy converter
        Converter dummy = mock(Converter.class);
        ByteBuffer original = ByteBuffer.wrap(new byte[] { 1, 2, 3, 4 });
        // WHEN
        ByteBuffer result = ByteBufferConversions.toByteBuffer(original, dummy);
        // THEN
        assertTrue(result.isReadOnly(), "Result must be read‑only");
        assertArrayEquals(new byte[] { 1, 2, 3, 4 }, new byte[] { result.get(0), result.get(1), result.get(2), result.get(3) }, "Content must be unchanged");
        // Verify that the converter was never called
        verifyNoInteractions(dummy);
    }
}
