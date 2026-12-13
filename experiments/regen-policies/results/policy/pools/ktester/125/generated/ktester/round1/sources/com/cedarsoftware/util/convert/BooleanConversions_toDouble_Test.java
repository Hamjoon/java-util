package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class BooleanConversions_toDouble_Test {

    /**
     * A mock {@link Converter}. The method under test does not use it, but it must be supplied.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Simple concrete {@link Converter} used for tests where a non‑null converter is required.
     */
//     private static final class DummyConverter extends Converter {
        // No implementation needed for these tests – the method under test never calls it.
    }

    @Test
    void toDouble_givenTrue_returnsOne() {
        // GIVEN
        Boolean source = Boolean.TRUE;
        // WHEN
        Double result = BooleanConversions.toDouble(source, mockConverter);
        // THEN
        assertEquals(CommonValues.DOUBLE_ONE, result, "Conversion of Boolean.TRUE should yield Double 1.0");
    }

    @Test
    void toDouble_givenFalse_returnsZero() {
        // GIVEN
        Boolean source = Boolean.FALSE;
        // WHEN
        Double result = BooleanConversions.toDouble(source, mockConverter);
        // THEN
        assertEquals(CommonValues.DOUBLE_ZERO, result, "Conversion of Boolean.FALSE should yield Double 0.0");
    }

    @Test
    void toDouble_givenNull_throwsNullPointerException() {
        // GIVEN
        Object source = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> BooleanConversions.toDouble(source, mockConverter), "Passing null should result in a NullPointerException because of the cast to Boolean");
    }

    @Test
    void toDouble_givenString_throwsClassCastException() {
        // GIVEN
        Object source = "some string";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> BooleanConversions.toDouble(source, mockConverter), "A non‑Boolean source must cause a ClassCastException during the cast");
    }

    @Test
    void toDouble_givenTrueWithNonNullConverter_returnsOne() {
        // GIVEN
        Boolean source = Boolean.valueOf(true);
        // WHEN
        Double result = BooleanConversions.toDouble(source, mockConverter);
        // THEN
        assertEquals(CommonValues.DOUBLE_ONE, result, "Converter argument is ignored – true Boolean should still map to 1.0");
    }

    @Test
    void toDouble_givenFalseWithNonNullConverter_returnsZero() {
        // GIVEN
        Boolean source = Boolean.valueOf(false);
        // WHEN
        Double result = BooleanConversions.toDouble(source, mockConverter);
        // THEN
        assertEquals(CommonValues.DOUBLE_ZERO, result, "Converter argument is ignored – false Boolean should still map to 0.0");
    }

    @Test
    void toDouble_givenBooleanValueOfTrue_returnsOne() {
        // GIVEN
        Boolean source = Boolean.valueOf("true");
        // WHEN
        Double result = BooleanConversions.toDouble(source, mockConverter);
        // THEN
        assertEquals(CommonValues.DOUBLE_ONE, result, "Boolean.valueOf(\"true\") must be treated as Boolean.TRUE and map to 1.0");
    }

    @Test
    void toDouble_givenBooleanValueOfFalse_returnsZero() {
        // GIVEN
        Boolean source = Boolean.valueOf("false");
        // WHEN
        Double result = BooleanConversions.toDouble(source, mockConverter);
        // THEN
        assertEquals(CommonValues.DOUBLE_ZERO, result, "Boolean.valueOf(\"false\") must be treated as Boolean.FALSE and map to 0.0");
    }

    @Test
    void toDouble_givenTrue_returnsSharedConstant() {
        // GIVEN
        Boolean source = Boolean.TRUE;
        // WHEN
        Double result = BooleanConversions.toDouble(source, mockConverter);
        // THEN
        assertSame(CommonValues.DOUBLE_ONE, result, "The method should return the cached constant CommonValues.DOUBLE_ONE for true");
    }

    @Test
    void toDouble_givenFalse_returnsSharedConstant() {
        // GIVEN
        Boolean source = Boolean.FALSE;
        // WHEN
        Double result = BooleanConversions.toDouble(source, mockConverter);
        // THEN
        assertSame(CommonValues.DOUBLE_ZERO, result, "The method should return the cached constant CommonValues.DOUBLE_ZERO for false");
    }
}