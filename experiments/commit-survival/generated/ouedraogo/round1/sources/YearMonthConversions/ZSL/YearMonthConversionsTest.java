package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.YearMonthConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.time.YearMonth;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class YearMonthConversionsTest {

    /**
     * Verify that a valid {@link YearMonth} instance is converted into a {@link Map}
     * containing the correct "year" and "month" entries and that the concrete
     * implementation returned is a {@link CompactLinkedMap}.
     */
    @Test
    public void testToMapReturnsCorrectEntries() {
        // Arrange
        YearMonth ym = YearMonth.of(2023, 5); // May 2023
        Converter converter = new Converter(new ConverterOptions());

        // Act
        Map<String, Object> result = YearMonthConversions.toMap(ym, converter);

        // Assert
        assertThat("Result should be a CompactLinkedMap", result, instanceOf(CompactLinkedMap.class));
        assertThat("Map should contain exactly two entries", result.size(), is(2));
        assertThat("Year entry should match", result.get("year"), is((Object)2023));
        assertThat("Month entry should match", result.get("month"), is((Object)5));
    }

    /**
     * The {@code converter} argument is not used by the implementation.
     * Passing {@code null} should therefore not cause a failure.
     */
    @Test
    public void testConverterArgumentCanBeNull() {
        // Arrange
        YearMonth ym = YearMonth.of(1999, 12); // December 1999

        // Act
        Map<String, Object> result = YearMonthConversions.toMap(ym, null);

        // Assert
        assertNotNull("Result map must not be null", result);
        assertEquals("Year must be 1999", 1999, result.get("year"));
        assertEquals("Month must be 12", 12, result.get("month"));
    }

    /**
     * Passing {@code null} as the source object should result in a {@link NullPointerException},
     * because the method attempts to call {@code getYear()} on the casted value.
     */
    @Test(expected = NullPointerException.class)
    public void testToMapWithNullSourceThrowsNPE() {
        // Arrange
        Converter converter = new Converter(new ConverterOptions());

        // Act
        YearMonthConversions.toMap(null, converter);

        // Assert is handled by the expected exception
    }

    /**
     * Passing an object that is not a {@link YearMonth} should result in a {@link ClassCastException}
     * due to the explicit cast inside the method.
     */
    @Test(expected = ClassCastException.class)
    public void testToMapWithInvalidSourceTypeThrowsClassCastException() {
        // Arrange
        String notAYearMonth = "2023-05";
        Converter converter = new Converter(new ConverterOptions());

        // Act
        YearMonthConversions.toMap(notAYearMonth, converter);

        // Assert is handled by the expected exception
    }

    /**
     * Ensure that the returned map is mutable and independent of the source {@link YearMonth}.
     * Adding a new entry should not affect the original {@code YearMonth} instance.
     */
    @Test
    public void testResultMapIsMutableAndIndependent() {
        // Arrange
        YearMonth ym = YearMonth.of(2000, 1);
        Converter converter = new Converter(new ConverterOptions());

        // Act
        Map<String, Object> result = YearMonthConversions.toMap(ym, converter);
        result.put("extra", "value");

        // Assert
        assertThat("Map should now contain three entries", result.size(), is(3));
        assertThat("Extra entry should be present", result.get("extra"), is((Object)"value"));
        // Verify that the original YearMonth is unchanged (immutability)
        assertEquals("Original YearMonth year unchanged", 2000, ym.getYear());
        assertEquals("Original YearMonth month unchanged", 1, ym.getMonthValue());
    }

    /**
     * Verify that the order of insertion is preserved (CompactLinkedMap maintains insertion order).
     * The expected order is: "year", "month", then any additional entries.
     */
    @Test
    public void testInsertionOrderIsPreserved() {
        // Arrange
        YearMonth ym = YearMonth.of(2021, 11);
        Converter converter = new Converter(new ConverterOptions());

        // Act
        Map<String, Object> result = YearMonthConversions.toMap(ym, converter);
        result.put("alpha", 1);
        result.put("beta", 2);

        // Assert
        String[] expectedKeys = {"year", "month", "alpha", "beta"};
        int index = 0;
        for (String key : result.keySet()) {
            assertEquals("Key order at position " + index, expectedKeys[index], key);
            index++;
        }
        assertEquals("All expected keys should be present", expectedKeys.length, index);
    }
}
