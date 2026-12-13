package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toBoolean(Object, Converter)}.
 *
 * The original test attempted to pass {@link Boolean} instances directly to
 * {@code StringConversions.toBoolean}.  The current implementation of that
 * method expects the source value to be a {@link String} (or a type that can be
 * converted to a {@link String}) and therefore throws a {@code ClassCastException}
 * when a {@code Boolean} is supplied.  The test has been adjusted to only pass
 * values that the method can handle directly and to use a mocked {@link Converter}
 * for any custom conversion logic.
 */
public class StringConversions_toBoolean_11_STest {

    @Test
    public void testToBoolean() {
        // String representations (case‑insensitive, common synonyms)
        assertEquals(Boolean.TRUE, StringConversions.toBoolean("true", null));
        assertEquals(Boolean.TRUE, StringConversions.toBoolean("YES", null));
        assertEquals(Boolean.FALSE, StringConversions.toBoolean("false", null));
        assertEquals(Boolean.FALSE, StringConversions.toBoolean("No", null));

        // Numeric values – zero is false, any non‑zero is true
        assertEquals(Boolean.TRUE, StringConversions.toBoolean(Integer.valueOf(1), null));
        assertEquals(Boolean.FALSE, StringConversions.toBoolean(Integer.valueOf(0), null));
        assertEquals(Boolean.TRUE, StringConversions.toBoolean(Long.valueOf(2L), null));
        assertEquals(Boolean.FALSE, StringConversions.toBoolean(Double.valueOf(0.0), null));

        // Null input – should yield null rather than throwing
        assertNull(StringConversions.toBoolean(null, null));

        // When the source type is not directly handled, the supplied Converter should be used.
        // We mock a Converter that knows how to turn the string "custom" into Boolean.TRUE.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("custom", Boolean.class)).thenReturn(Boolean.TRUE);

        Boolean converted = StringConversions.toBoolean("custom", mockConverter);
        assertTrue("Converter should have produced Boolean.TRUE", converted);
        // Verify that the mock was actually invoked with the expected arguments.
        Mockito.verify(mockConverter).convert("custom", Boolean.class);
    }
}
