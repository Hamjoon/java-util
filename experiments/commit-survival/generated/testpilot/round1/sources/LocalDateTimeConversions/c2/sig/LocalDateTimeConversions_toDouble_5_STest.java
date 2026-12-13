package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

/**
 * Tests for {@link LocalDateTimeConversions#toDouble(Object, Converter)}.
 */
public class LocalDateTimeConversions_toDouble_5_STest {

    @Test
    public void testToDouble() {
        // ----- happy path: convert a LocalDateTime to a double epoch value -----
        LocalDateTime ldt = LocalDateTime.of(2021, 5, 15, 12, 30, 45, 123_456_789);
        double expected = ldt.toEpochSecond(ZoneOffset.UTC) + ldt.getNano() / 1_000_000_000d;

        // the Converter argument is not used by the implementation, but we provide a mock to satisfy the signature
        Converter mockConverter = Mockito.mock(Converter.class);

        double actual = LocalDateTimeConversions.toDouble(ldt, mockConverter);
        assertEquals("The double representation of the LocalDateTime is incorrect",
                expected, actual, 1e-12);

        // ----- error path: passing an unsupported type should raise IllegalArgumentException -----
        try {
            LocalDateTimeConversions.toDouble("not a date", mockConverter);
            fail("Expected IllegalArgumentException when converting an unsupported type");
        } catch (IllegalArgumentException ignored) {
            // expected exception
        }
    }
}
