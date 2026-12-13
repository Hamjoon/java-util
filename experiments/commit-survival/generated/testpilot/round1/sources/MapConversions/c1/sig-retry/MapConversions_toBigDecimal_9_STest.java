package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toBigDecimal(Object, Converter)}.
 */
public class MapConversions_toBigDecimal_9_STest {

    @Test
    public void testToBigDecimal() {
        // Arrange – create a mock Converter that knows how to turn a String or Integer into a BigDecimal
        Converter converter = Mockito.mock(Converter.class);
        BigDecimal fromString = new BigDecimal("123.45");
        BigDecimal fromInt = BigDecimal.TEN; // 10

        Mockito.when(converter.convert("123.45", BigDecimal.class)).thenReturn(fromString);
        Mockito.when(converter.convert(10, BigDecimal.class)).thenReturn(fromInt);

        // Act & Assert

        // 1. Null input should throw NullPointerException (the current implementation does not accept null)
        assertThrows(NullPointerException.class,
                () -> MapConversions.toBigDecimal(null, converter));

        // 2. If the source is already a BigDecimal it should be returned unchanged
        assertSame("Existing BigDecimal should be returned as‑is", fromString,
                MapConversions.toBigDecimal(fromString, converter));

        // 3. String that can be parsed as a number should be converted via the Converter
        assertEquals("String should be converted to BigDecimal", fromString,
                MapConversions.toBigDecimal("123.45", converter));

        // 4. Integer should be converted via the Converter as well
        assertEquals("Integer should be converted to BigDecimal", fromInt,
                MapConversions.toBigDecimal(10, converter));
    }
}
