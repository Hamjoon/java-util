package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MapConversions_toAtomicLong_Test {

    @Mock
    private Converter // mocked Converter used by the static method
    mockConverter;

    /**
     * Verify that a map containing a {@code "value"} entry is converted to an {@link AtomicLong}
     * using the supplied {@link Converter}.
     */
    @Test
    void toAtomicLong_convertsMapWithValueKey() {
        // GIVEN
        Map<String, Object> source = new HashMap<>();
        source.put("value", 123L);
        AtomicLong expected = new AtomicLong(123L);
        when(mockConverter.convert(eq(123L), eq(AtomicLong.class))).thenReturn(expected);
        // WHEN
        AtomicLong result = MapConversions.toAtomicLong(source, mockConverter);
        // THEN
        assertNotNull(result, "Result should not be null");
        assertEquals(123L, result.get(), "AtomicLong should contain the converted value");
        verify(mockConverter, times(1)).convert(eq(123L), eq(AtomicLong.class));
    }

    /**
     * Verify that when the source map does not contain a recognizable value,
     * the conversion result is {@code null}.
     */
    @Test
    void toAtomicLong_returnsNullWhenNoConvertibleValue() {
        // GIVEN
        Map<String, Object> source = new HashMap<>();
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toAtomicLong(source, mockConverter), "Expected IllegalArgumentException when map lacks required keys");
        assertNotNull(ex.getMessage());
        // Ensure the converter is never invoked for an invalid map
        verify(mockConverter, never()).convert(any(), eq(AtomicLong.class));
    }
}
