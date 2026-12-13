package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import java.time.YearMonth;
import java.util.Map;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class YearMonthConversionsTest {

    /**
     * Verify that a normal YearMonth instance is converted into a map that
     * contains the expected keys and values, that the map implementation is
     * a CompactMap, and that the insertion order of the keys is preserved.
     */
    @Test
    public void testToMapNormal() {
        // Arrange
        YearMonth ym = YearMonth.of(2023, 5); // May 2023
        Converter converter = new Converter(new ConverterOptions());

        // Act
        Map result = YearMonthConversions.toMap(ym, converter);

        // Assert – map type
        assertTrue("Result should be an instance of CompactMap",
                result instanceof CompactMap);

        // Assert – size and content
        assertEquals("Map should contain exactly two entries", 2, result.size());
        assertEquals("Year value should match", 2023, result.get("year"));
        assertEquals("Month value should match", 5, result.get("month"));

        // Assert – insertion order (year first, month second)
        List<String> keysInOrder = new ArrayList<>();
        for (Object key : result.keySet()) {
            keysInOrder.add((String) key);
        }
        assertThat("Keys should be in insertion order", keysInOrder, contains("year", "month"));
    }

    /**
     * Passing a null reference as the source object should result in a
     * NullPointerException because the method casts the argument to YearMonth
     * without a null‑check.
     */
    @Test(expected = NullPointerException.class)
    public void testToMapNullSource() {
        Converter converter = new Converter(new ConverterOptions());
        YearMonthConversions.toMap(null, converter);
    }

    /**
     * Passing an object that is not a YearMonth should cause a ClassCastException
     * due to the unchecked cast inside the method.
     */
    @Test(expected = ClassCastException.class)
    public void testToMapInvalidSourceType() {
        Converter converter = new Converter(new ConverterOptions());
        String notAYearMonth = "2023-05";
        YearMonthConversions.toMap(notAYearMonth, converter);
    }

    /**
     * The returned map must be mutable – we can add a new entry and retrieve it.
     * This also indirectly confirms that the map is a concrete implementation
     * (CompactMap) rather than an immutable view.
     */
    @Test
    public void testReturnedMapIsMutable() {
        YearMonth ym = YearMonth.of(1999, 12);
        Converter converter = new Converter(new ConverterOptions());

        Map<String, Object> map = YearMonthConversions.toMap(ym, converter);

        // Add a new entry
        map.put("extra", "value");

        // Verify the new entry exists
        assertEquals("Mutable map should retain newly added entry", "value", map.get("extra"));
        assertEquals("Map size should now be three", 3, map.size());
    }

    /**
     * Verify that the map returned by toMap does not share state with other
     * invocations – each call should produce a fresh map instance.
     */
    @Test
    public void testMapsAreIndependent() {
        YearMonth ym1 = YearMonth.of(2000, 1);
        YearMonth ym2 = YearMonth.of(2001, 2);
        Converter converter = new Converter(new ConverterOptions());

        Map<String, Object> map1 = YearMonthConversions.toMap(ym1, converter);
        Map<String, Object> map2 = YearMonthConversions.toMap(ym2, converter);

        // Mutate map1 and ensure map2 is unaffected
        map1.put("extra", "onlyInMap1");

        assertTrue("Map2 should not contain key added to Map1", !map2.containsKey("extra"));
        assertEquals("Map2 should still contain only the original two entries", 2, map2.size());
    }
}
