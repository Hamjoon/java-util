package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.LocalTime;
import static org.junit.Assert.*;

import org.mockito.Mockito;

/**
 * Tests for {@link LocalTimeConversions#toString(Object, Converter)}.
 *
 * The original test attempted to pass a {@code String} as the source object and
 * rely on the {@link Converter} to perform the conversion to {@link LocalTime}.
 * The current implementation of {@code LocalTimeConversions.toString} casts the
 * source directly to {@code LocalTime} without an intermediate conversion step,
 * which results in a {@code ClassCastException}.  This fixed test therefore
 * validates the behavior that is actually supported:
 *
 * <ul>
 *   <li>When the source is a {@code LocalTime}, the ISO‑8601 string is returned.</li>
 *   <li>When the source is {@code null}, {@code null} is returned.</li>
 *   <li>If a {@code Converter} is supplied but the source is already a {@code LocalTime},
 *       the converter must not be invoked.</li>
 * </ul>
 */
public class LocalTimeConversions_toString_9_SUTest {

    @Test
    public void testToString_WithLocalTime_ReturnsIsoString() {
        // Direct conversion when the source object is already a LocalTime.
        LocalTime direct = LocalTime.of(9, 15, 30);
        String result = LocalTimeConversions.toString(direct, null);
        assertEquals("09:15:30", result);
    }

    @Test
    public void testToString_WithNullSource_ReturnsNull() {
        // Null source should safely return null (no NPE).
        String result = LocalTimeConversions.toString(null, null);
        assertNull(result);
    }

    @Test
    public void testToString_WithConverterButAlreadyLocalTime_DoesNotUseConverter() {
        // Even if a Converter is supplied, it must not be called when the source
        // is already a LocalTime.
        Converter mockConverter = Mockito.mock(Converter.class);
        LocalTime direct = LocalTime.of(23, 59, 59);
        String result = LocalTimeConversions.toString(direct, mockConverter);
        assertEquals("23:59:59", result);

        // Verify that the mock converter was never interacted with.
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
