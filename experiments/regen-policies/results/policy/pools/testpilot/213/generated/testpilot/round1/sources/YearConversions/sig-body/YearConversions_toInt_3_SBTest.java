package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.Year;

/**
 * Tests for {@link YearConversions#toInt(Object, Converter)}.
 */
public class YearConversions_toInt_3_SBTest {

    @Test
    public void testToInt() {
        // Arrange: a valid Year instance and a dummy Converter (not used by the method)
        Year year2021 = Year.of(2021);
        Converter dummyConverter = Mockito.mock(Converter.class);

        // Act: convert the Year to int
        int result = YearConversions.toInt(year2021, dummyConverter);

        // Assert: the returned int matches the Year value
        assertEquals(2021, result);

        // ---- Edge cases ----

        // Null input should throw NullPointerException (the cast fails)
        try {
            YearConversions.toInt(null, dummyConverter);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException expected) {
            // expected behaviour
        }

        // Wrong type should throw ClassCastException
        try {
            YearConversions.toInt("2022", dummyConverter);
            fail("Expected ClassCastException for non-Year input");
        } catch (ClassCastException expected) {
            // expected behaviour
        }
    }
}
