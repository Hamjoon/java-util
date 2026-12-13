package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.Map;

/**
 * Unit tests for {@link EnumConversions}.
 * The class under test has package‑private visibility, therefore the test class
 * resides in the same package to gain access to the {@code toMap} method.
 */
public class EnumConversionsTest {

    /** Simple enum used for the happy‑path tests. */
    private enum SampleEnum {
        ONE, TWO
    }

    /** Helper to create a minimal {@link Converter} instance – the method under test does not use it. */
    private static Converter createConverter() {
        // ConverterOptions has a public no‑arg constructor according to the supplied API.
        return new Converter(new ConverterOptions());
    }

    /**
     * Basic functionality test – an enum instance is converted to a map containing a single entry
     * with key {@code "name"} and the enum constant name as value.
     */
    @Test
    public void testToMap_WithEnum_ReturnsCorrectMap() {
        Converter converter = createConverter();

        Map result = EnumConversions.toMap(SampleEnum.ONE, converter);

        // Verify the concrete map implementation
        assertThat(result, instanceOf(CompactLinkedMap.class));

        // Verify map contents
        assertThat(result, aMapWithSize(1));
        assertTrue("Map should contain key 'name'", result.containsKey("name"));
        assertEquals("Enum name should be stored", "ONE", result.get("name"));
    }

    /**
     * Verify that the returned map is mutable – we can add a new entry without exception.
     */
    @Test
    public void testToMap_MapIsMutable() {
        Converter converter = createConverter();

        Map<String, Object> result = EnumConversions.toMap(SampleEnum.TWO, converter);
        result.put("extra", 42);

        assertThat(result, aMapWithSize(2));
        assertEquals(42, result.get("extra"));
    }

    /**
     * Passing {@code null} as the source object should raise a {@link NullPointerException}
     * because the method casts the argument to {@link Enum} without a null‑check.
     */
    @Test(expected = NullPointerException.class)
    public void testToMap_NullFrom_ThrowsNullPointerException() {
        Converter converter = createConverter();
        EnumConversions.toMap(null, converter);
    }

    /**
     * Passing an object that is not an {@link Enum} should raise a {@link ClassCastException}
     * due to the unchecked cast inside the method.
     */
    @Test(expected = ClassCastException.class)
    public void testToMap_NonEnumFrom_ThrowsClassCastException() {
        Converter converter = createConverter();
        EnumConversions.toMap("I am not an enum", converter);
    }

    /**
     * The {@code converter} argument is not used by the implementation, but it must be
     * non‑null to avoid a potential {@link NullPointerException} if the implementation
     * changes. This test confirms that a {@code null} converter currently does **not**
     * cause a failure (the method simply ignores it). If future versions start using it,
     * this test will highlight the regression.
     */
    @Test
    public void testToMap_NullConverter_DoesNotThrow() {
        // Current implementation ignores the converter, so we expect normal behaviour.
        Map result = EnumConversions.toMap(SampleEnum.ONE, null);
        assertThat(result, aMapWithSize(1));
        assertEquals("ONE", result.get("name"));
    }
}
