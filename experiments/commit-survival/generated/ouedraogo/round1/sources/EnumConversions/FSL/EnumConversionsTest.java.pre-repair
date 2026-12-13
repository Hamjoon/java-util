package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.EnumConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class EnumConversionsTest {

    // Simple enum used for testing
    private enum SampleEnum {
        ONE,
        TWO,
        THREE
    }

    /**
     * Verify that {@code EnumConversions.toMap} returns a map containing a single entry
     * with key "name" and the enum constant's {@code name()} as the value.
     */
    @Test
    public void testToMapReturnsMapWithEnumName() {
        // Arrange
        SampleEnum enumValue = SampleEnum.TWO;
        Converter converter = new Converter(new ConverterOptions()); // the converter is not used internally

        // Act
        Map<String, Object> result = EnumConversions.toMap(enumValue, converter);

        // Assert
        assertNotNull("Resulting map must not be null", result);
        // The concrete implementation should be CompactLinkedMap
        assertTrue("Resulting map should be an instance of CompactLinkedMap",
                result instanceof CompactLinkedMap);
        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertTrue("Map must contain the key \"name\"", result.containsKey("name"));
        assertEquals("The value for key \"name\" must be the enum constant's name",
                enumValue.name(), result.get("name"));
    }

    /**
     * Verify that passing {@code null} as the enum argument results in a {@link NullPointerException}.
     * The method casts the argument to {@code Enum} and then dereferences it, so a NPE is expected.
     */
    @Test(expected = NullPointerException.class)
    public void testToMapWithNullEnumThrowsNPE() {
        // Arrange
        Converter converter = new Converter(new ConverterOptions());

        // Act
        EnumConversions.toMap(null, converter);

        // Assert is handled by the expected exception
    }

    /**
     * Verify that the {@code Converter} argument is ignored by the method.
     * Supplying a mock or a real converter should not affect the outcome.
     */
    @Test
    public void testToMapIgnoresConverterArgument() {
        // Arrange
        SampleEnum enumValue = SampleEnum.ONE;
        // Using a real Converter instance with default options
        Converter realConverter = new Converter(new ConverterOptions());

        // Act
        Map<String, Object> mapWithRealConverter = EnumConversions.toMap(enumValue, realConverter);
        // Act again with a different Converter instance (could be a mock if needed)
        Converter anotherConverter = new Converter(new ConverterOptions());
        Map<String, Object> mapWithAnotherConverter = EnumConversions.toMap(enumValue, anotherConverter);

        // Assert
        assertEquals("Both maps should be equal regardless of the Converter supplied",
                mapWithRealConverter, mapWithAnotherConverter);
        assertEquals("Map should still contain the correct enum name",
                enumValue.name(), mapWithRealConverter.get("name"));
    }

    /**
     * Verify that the map returned by {@code toMap} is mutable – callers can add additional entries.
     */
    @Test
    public void testReturnedMapIsMutable() {
        // Arrange
        SampleEnum enumValue = SampleEnum.THREE;
        Converter converter = new Converter(new ConverterOptions());
        Map<String, Object> map = EnumConversions.toMap(enumValue, converter);

        // Act
        map.put("extra", 42);

        // Assert
        assertEquals("Map should now contain two entries", 2, map.size());
        assertEquals("Extra entry must be stored correctly", 42, map.get("extra"));
    }
}
