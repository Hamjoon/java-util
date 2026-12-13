package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.ByteBuffer;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.nio.InvalidMarkException;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ByteBufferConversions_toByteBuffer_Test {

    /**
     * A mock {@link Converter} – the method under test does not use it, but it must be supplied.
     */
    @Mock
    private Converter mockConverter;

    /**
     * A mutable {@link ByteBuffer} used as the source object for the conversion.
     */
    private ByteBuffer sourceBuffer;

    /**
     * Simple stub implementation of {@link Converter} used for the “converter ignored” test.
     */
//     private static class DummyConverter extends Converter {
        // No behaviour required – the method under test does not invoke any Converter methods.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a buffer with known content and a non‑zero position.
        sourceBuffer = ByteBuffer.allocate(8);
        sourceBuffer.put(new byte[] { 0, 1, 2, 3, 4, 5, 6, 7 });
        // set a distinct position
        sourceBuffer.position(2);
        // set a distinct limit
        sourceBuffer.limit(6);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no test leaks state.
        sourceBuffer = null;
    }

    /**
     * Supplies a heap and a direct buffer with known content.
     */
    private static Stream<Arguments> validBufferProvider() {
        ByteBuffer heap = ByteBuffer.allocate(4);
        heap.putInt(0x01020304);
        heap.flip();
        ByteBuffer direct = ByteBuffer.allocateDirect(2);
        direct.put((byte) 0xAA);
        direct.put((byte) 0x55);
        direct.flip();
        return Stream.of(Arguments.of("Heap ByteBuffer with 0x01020304", heap), Arguments.of("Direct ByteBuffer with 0xAA,0x55", direct));
    }

    private static Stream<Arguments> nonByteBufferProvider() {
        return Stream.of(Arguments.of("String instance", "some string"), Arguments.of("int array", new int[] { 1, 2, 3 }));
    }

    /**
     * Verify that {@code toByteBuffer} returns a read‑only view of the supplied {@link ByteBuffer}
     * and that the view has the same capacity, limit and remaining bytes as the original at the
     * moment of conversion.
     */
    @Test
    void toByteBuffer_returnsReadOnlyBufferWithSameContent() {
        // GIVEN – a mutable ByteBuffer (created in @BeforeEach) and a mock Converter
        // WHEN
        ByteBuffer result = ByteBufferConversions.toByteBuffer(sourceBuffer, mockConverter);
        // THEN
        assertNotNull(result, "Resulting buffer should not be null");
        assertTrue(result.isReadOnly(), "Resulting buffer must be read‑only");
        assertEquals(sourceBuffer.capacity(), result.capacity(), "Capacity should be unchanged");
        assertEquals(sourceBuffer.limit(), result.limit(), "Limit should be unchanged");
        assertEquals(sourceBuffer.position(), result.position(), "Position should be unchanged");
        // Verify that the underlying bytes are identical.
        byte[] expected = new byte[sourceBuffer.remaining()];
        sourceBuffer.slice().get(expected);
        byte[] actual = new byte[result.remaining()];
        result.slice().get(actual);
        assertArrayEquals(expected, actual, "Byte content should be identical");
    }

    /**
     * Ensure that the original buffer remains mutable after the conversion and that the
     * returned buffer is a distinct object (i.e., not the same reference).
     */
    @Test
    void toByteBuffer_doesNotModifyOriginalBufferAndReturnsNewInstance() {
        // GIVEN
        // duplicate to keep a copy for later comparison
        ByteBuffer original = sourceBuffer.duplicate();
        // WHEN
        ByteBuffer readOnly = ByteBufferConversions.toByteBuffer(sourceBuffer, mockConverter);
        // THEN
        assertNotSame(sourceBuffer, readOnly, "Method should return a new buffer instance");
        assertFalse(sourceBuffer.isReadOnly(), "Original buffer must stay mutable");
        // The original buffer's position, limit and capacity must stay exactly as they were.
        assertEquals(original.position(), sourceBuffer.position(), "Original position unchanged");
        assertEquals(original.limit(), sourceBuffer.limit(), "Original limit unchanged");
        assertEquals(original.capacity(), sourceBuffer.capacity(), "Original capacity unchanged");
        // Mutating the original after conversion should be reflected in the read‑only view
        // (as they share the same backing array).
        sourceBuffer.put(2, (byte) 99);
        assertEquals(99, readOnly.get(2), "Read‑only view should reflect changes to the backing data");
    }

    /**
     * Parameterized test for valid heap and direct {@link ByteBuffer} conversions.
     *
     * The test verifies that the returned buffer:
     * <ul>
     *   <li>is read‑only</li>
     *   <li>contains the same bytes as the source</li>
     *   <li>is a distinct instance</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index} => {0}")
    @MethodSource("validBufferProvider")
    void toByteBuffer_validBuffers(String description, ByteBuffer source) {
        // WHEN
        ByteBuffer result = ByteBufferConversions.toByteBuffer(source, mockConverter);
        // THEN
        assertNotNull(result, "Result must not be null");
        assertTrue(result.isReadOnly(), "Result must be read‑only");
        assertNotSame(source, result, "Result must be a distinct instance");
        // Compare the full content (capacity) because the source buffers are freshly created
        // and have position = 0, limit = capacity.
        byte[] expected = new byte[source.capacity()];
        source.duplicate().get(expected);
        byte[] actual = new byte[result.capacity()];
        result.duplicate().get(actual);
        assertArrayEquals(expected, actual, "Content of the read‑only view must match the source");
    }

    /**
     * Passing {@code null} as the source must result in a {@link NullPointerException}.
     */
    @Test
    void toByteBuffer_nullSource_throwsNPE() {
        assertThrows(NullPointerException.class, () -> ByteBufferConversions.toByteBuffer(null, mockConverter), "Null source should cause NullPointerException");
    }

    /**
     * Non‑ByteBuffer arguments must cause a {@link ClassCastException}.
     */
    @ParameterizedTest(name = "{index} => {0}")
    @MethodSource("nonByteBufferProvider")
    void toByteBuffer_nonByteBufferInputs(String description, Object nonBuffer) {
        assertThrows(ClassCastException.class, () -> ByteBufferConversions.toByteBuffer(nonBuffer, mockConverter), "Non‑ByteBuffer input should cause ClassCastException");
    }

    /**
     * A source buffer that is already read‑only should still return a read‑only view.
     */
    @Test
    void toByteBuffer_readOnlySource_returnsReadOnlyDistinctView() {
        // GIVEN – a read‑only source buffer with three known bytes
        ByteBuffer source = ByteBuffer.allocate(3).put((byte) 0x01).put((byte) 0x02).put((byte) 0x03).asReadOnlyBuffer();
        // WHEN
        ByteBuffer result = ByteBufferConversions.toByteBuffer(source, mockConverter);
        // THEN
        assertTrue(result.isReadOnly(), "Returned buffer must be read‑only");
        // The spec does not guarantee a new instance, but we assert that the content matches.
        assertEquals(source.capacity(), result.capacity(), "Capacity must be unchanged");
        assertEquals(source.limit(), result.limit(), "Limit must be unchanged");
        assertEquals(source.position(), result.position(), "Position must be unchanged");
        // Verify content
        byte[] expected = new byte[source.remaining()];
        source.slice().get(expected);
        byte[] actual = new byte[result.remaining()];
        result.slice().get(actual);
        assertArrayEquals(expected, actual, "Content must be identical");
        // It is acceptable if the same instance is returned, but we still check distinctness
        // to match the typical behaviour of asReadOnlyBuffer().
        assertNotSame(source, result, "Result should be a distinct view (not the same instance)");
    }

    /**
     * Verify that the conversion does **not** modify the original buffer's position,
     * limit or mark. The read‑only view should reflect the same position/limit at the
     * moment of conversion, and its mark should be undefined.
     */
    @Test
    void toByteBuffer_originalStatePreserved_andMarkUndefined() {
        // GIVEN – a buffer with a mark, custom position and limit
        ByteBuffer source = ByteBuffer.allocate(6);
        source.put((byte) 0xAA).put((byte) 0xBB).put((byte) 0xCC);
        // position = 0, limit = 3
        source.flip();
        source.position(1);
        source.limit(3);
        // mark at position 1
        source.mark();
        // Capture original state for later comparison
        int originalPos = source.position();
        int originalLim = source.limit();
        int originalCap = source.capacity();
        // WHEN
        ByteBuffer result = ByteBufferConversions.toByteBuffer(source, mockConverter);
        // THEN – original buffer unchanged
        assertEquals(originalPos, source.position(), "Original position unchanged");
        assertEquals(originalLim, source.limit(), "Original limit unchanged");
        assertEquals(originalCap, source.capacity(), "Original capacity unchanged");
        // original mark must still be valid – should not throw
        source.reset();
        // THEN – result buffer mirrors position/limit but has no mark
        assertEquals(originalPos, result.position(), "Result position mirrors source");
        assertEquals(originalLim, result.limit(), "Result limit mirrors source");
        assertEquals(originalCap, result.capacity(), "Result capacity mirrors source");
        assertThrows(InvalidMarkException.class, result::reset, "Result buffer's mark should be undefined after asReadOnlyBuffer()");
    }

    /**
     * Verify that changes to the underlying data *after* conversion are visible through
     * the read‑only view (the buffers share the same backing memory).
     */
    @Test
    void toByteBuffer_modifyingOriginalReflectsInReadOnlyView() {
        // GIVEN – a buffer with an int value
        ByteBuffer source = ByteBuffer.allocate(4).putInt(0x0A0B0C0D).flip();
        // WHEN – obtain a read‑only view
        ByteBuffer readOnly = ByteBufferConversions.toByteBuffer(source, mockConverter);
        // THEN – initial content matches
        assertEquals(0x0A0B0C0D, readOnly.getInt(0), "Initial content must match");
        // MODIFY the original buffer's backing bytes
        source.putInt(0, 0x11223344);
        // THEN – the read‑only view sees the modification
        assertEquals(0x11223344, readOnly.getInt(0), "Read‑only view should reflect modifications to the underlying data");
    }

    /**
     * The {@code converter} argument is ignored by the implementation.
     * Supplying a non‑null dummy converter must not affect the result.
     */
    @Test
    void toByteBuffer_converterParameterIgnored() {
        // GIVEN – a dummy (mock) converter implementation
        Converter dummy = mockConverter;
        ByteBuffer source = ByteBuffer.allocate(2).put((byte) 0x11).put((byte) 0x22).flip();
        // WHEN
        ByteBuffer result = ByteBufferConversions.toByteBuffer(source, dummy);
        // THEN – same expectations as when the converter is null
        assertTrue(result.isReadOnly(), "Result must be read‑only");
        assertNotSame(source, result, "Result must be a distinct instance");
        byte[] expected = new byte[source.capacity()];
        source.duplicate().get(expected);
        byte[] actual = new byte[result.capacity()];
        result.duplicate().get(actual);
        assertArrayEquals(expected, actual, "Content must be identical regardless of converter");
    }
}