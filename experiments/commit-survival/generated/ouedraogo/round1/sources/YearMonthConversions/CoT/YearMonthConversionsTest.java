package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import java.time.YearMonth;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class YearMonthConversionsTest {

    /**
     * List of public methods in {@code YearMonthConversions}.
     *
     * <pre>
     * static Map toMap(Object from, Converter converter)
     * </pre>
     */

    /**
     * Basic functionality test – a valid {@link YearMonth} should be converted
     * to a map containing the correct {@code "year"} and {@code "month"} entries.
     */
    @Test
    public void testToMap_NormalCase() {
        YearMonth ym = YearMonth.of(2023, 7);               // July 2023
        Converter converter = org.mockito.Mockito.mock(Converter.class); // not used by the method

        Map result = YearMonthConversions.toMap(ym, converter);

        // The returned map must be a CompactLinkedMap (the implementation used)
        assertTrue("Result map should be a CompactLinkedMap",
                result instanceof CompactLinkedMap);

        // Verify the expected keys and values
        assertThat(result, allOf(
                hasEntry("year", (Object) 2023),
                hasEntry("month", (Object) 7)
        ));

        // No extra keys should be present
        assertEquals("Map should contain exactly two entries", 2, result.size());
    }

    /**
     * Edge case – {@code from} is {@code null}.
     * The method attempts to call {@code getYear()} on a null reference,
     * which results in a {@link NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testToMap_NullFrom() {
        Converter converter = org.mockito.Mockito.mock(Converter.class);
        YearMonthConversions.toMap(null, converter);
    }

    /**
     * Edge case – {@code from} is not a {@link YearMonth}.
     * The cast performed inside the method will fail, throwing a {@link ClassCastException}.
     */
    @Test(expected = ClassCastException.class)
    public void testToMap_InvalidFromType() {
        Converter converter = org.mockito.Mockito.mock(Converter.class);
        // Pass an object of an unrelated type (e.g., a String)
        YearMonthConversions.toMap("2023-07", converter);
    }

    /**
     * Edge case – {@code converter} is {@code null}.
     * The method does not use the {@code converter} argument, so it should behave
     * exactly like the normal case and return a correctly populated map.
     */
    @Test
    public void testToMap_NullConverter() {
        YearMonth ym = YearMonth.of(1999, 12);   // December 1999
        Map result = YearMonthConversions.toMap(ym, null);

        assertTrue(result instanceof CompactLinkedMap);
        assertThat(result, allOf(
                hasEntry("year", (Object) 1999),
                hasEntry("month", (Object) 12)
        ));
        assertEquals(2, result.size());
    }
}
