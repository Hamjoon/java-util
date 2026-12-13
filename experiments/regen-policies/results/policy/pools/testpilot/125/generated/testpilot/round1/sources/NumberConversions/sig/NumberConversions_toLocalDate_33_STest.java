package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;

/**
 * Tests for {@link NumberConversions#toLocalDate(Object, Converter)}.
 */
public class NumberConversions_toLocalDate_33_STest {

    @Test
    public void testToLocalDate() {
        // Arrange: a LocalDate instance that should be returned unchanged.
        LocalDate expected = LocalDate.of(2023, 5, 17);

        // Act: invoke the conversion method with the LocalDate itself.
        LocalDate actual = NumberConversions.toLocalDate(expected, null);

        // Assert: the result must be the same instance (or at least equal).
        assertSame("The same LocalDate instance should be returned", expected, actual);
        assertEquals("The LocalDate value should be unchanged", expected, actual);
    }
}
