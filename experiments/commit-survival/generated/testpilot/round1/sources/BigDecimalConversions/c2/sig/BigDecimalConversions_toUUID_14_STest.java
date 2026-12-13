package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.UUID;
import org.mockito.Mockito;

/**
 * Tests for {@link BigDecimalConversions#toUUID(Object, Converter)}.
 */
public class BigDecimalConversions_toUUID_14_STest {

    @Test
    public void testToUUID() {
        // Arrange – a mock Converter (the method under test does not depend on it for these cases)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Convert from a UUID string
        UUID expected = UUID.randomUUID();
        String uuidString = expected.toString();
        UUID fromString = BigDecimalConversions.toUUID(uuidString, mockConverter);
        assertEquals("String representation should be parsed to the same UUID", expected, fromString);

        // 2. Convert from an actual UUID instance (should be returned unchanged)
        UUID fromUuid = BigDecimalConversions.toUUID(expected, mockConverter);
        assertSame("Passing a UUID should return the same instance", expected, fromUuid);

        // 3. Convert from null (should return null)
        assertNull("Null input should produce null output", BigDecimalConversions.toUUID(null, mockConverter));
    }
}
