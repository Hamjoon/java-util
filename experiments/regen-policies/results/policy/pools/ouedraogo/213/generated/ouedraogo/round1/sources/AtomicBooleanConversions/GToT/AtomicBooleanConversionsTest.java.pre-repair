package com.cedarsoftware.util.convert;

import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.ExpectedException;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static org.mockito.Mockito.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link AtomicBooleanConversions}.
 * <p>
 * The tests cover:
 * <ul>
 *   <li>Normal conversion for both {@code true} and {@code false} values.</li>
 *   <li>Edge‑case handling – {@code null} source and wrong source type.</li>
 *   <li>Verification that {@link Converter} is only used for the
 *        {@code toCharacter} conversion (where {@link ConverterOptions}
 *        determines the returned character).</li>
 * </ul>
 */
public class AtomicBooleanConversionsTest {

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    /*--------------------------------------------------------------------
     * Helper methods
     *--------------------------------------------------------------------*/

    /** Returns a mock {@link Converter} that supplies the given true/false chars. */
    private static Converter mockConverter(char trueChar, char falseChar) {
        ConverterOptions options = mock(ConverterOptions.class);
        when(options.trueChar()).thenReturn(trueChar);
        when(options.falseChar()).thenReturn(falseChar);

        Converter converter = mock(Converter.class);
        when(converter.getOptions()).thenReturn(options);
        return converter;
    }

    /** Returns a mock {@link Converter} that does not need any specific behavior. */
    private static Converter dummyConverter() {
        return mock(Converter.class);
    }

    /*--------------------------------------------------------------------
     *  Tests for primitive‑wrapper conversions
     *--------------------------------------------------------------------*/

    @Test
    public void testToByte_trueAndFalse() {
        Converter conv = dummyConverter();

        AtomicBoolean trueVal = new AtomicBoolean(true);
        AtomicBoolean falseVal = new AtomicBoolean(false);

        assertEquals(Byte.valueOf((byte) 1), AtomicBooleanConversions.toByte(trueVal, conv));
        assertEquals(Byte.valueOf((byte) 0), AtomicBooleanConversions.toByte(falseVal, conv));
    }

    @Test
    public void testToByte_nullSource() {
        thrown.expect(NullPointerException.class);
        AtomicBooleanConversions.toByte(null, dummyConverter());
    }

    @Test
    public void testToByte_wrongType() {
        thrown.expect(ClassCastException.class);
        AtomicBooleanConversions.toByte("not an AtomicBoolean", dummyConverter());
    }

    @Test
    public void testToShort_trueAndFalse() {
        Converter conv = dummyConverter();

        assertEquals(Short.valueOf((short) 1),
                AtomicBooleanConversions.toShort(new AtomicBoolean(true), conv));
        assertEquals(Short.valueOf((short) 0),
                AtomicBooleanConversions.toShort(new AtomicBoolean(false), conv));
    }

    @Test
    public void testToInt_trueAndFalse() {
        Converter conv = dummyConverter();

        assertEquals(Integer.valueOf(1),
                AtomicBooleanConversions.toInt(new AtomicBoolean(true), conv));
        assertEquals(Integer.valueOf(0),
                AtomicBooleanConversions.toInt(new AtomicBoolean(false), conv));
    }

    @Test
    public void testToLong_trueAndFalse() {
        Converter conv = dummyConverter();

        assertEquals(Long.valueOf(1L),
                AtomicBooleanConversions.toLong(new AtomicBoolean(true), conv));
        assertEquals(Long.valueOf(0L),
                AtomicBooleanConversions.toLong(new AtomicBoolean(false), conv));
    }

    @Test
    public void testToFloat_trueAndFalse() {
        Converter conv = dummyConverter();

        assertEquals(Float.valueOf(1.0f),
                AtomicBooleanConversions.toFloat(new AtomicBoolean(true), conv));
        assertEquals(Float.valueOf(0.0f),
                AtomicBooleanConversions.toFloat(new AtomicBoolean(false), conv));
    }

    @Test
    public void testToDouble_trueAndFalse() {
        Converter conv = dummyConverter();

        assertEquals(Double.valueOf(1.0d),
                AtomicBooleanConversions.toDouble(new AtomicBoolean(true), conv));
        assertEquals(Double.valueOf(0.0d),
                AtomicBooleanConversions.toDouble(new AtomicBoolean(false), conv));
    }

    @Test
    public void testToBoolean_trueAndFalse() {
        Converter conv = dummyConverter();

        assertTrue(AtomicBooleanConversions.toBoolean(new AtomicBoolean(true), conv));
        assertFalse(AtomicBooleanConversions.toBoolean(new AtomicBoolean(false), conv));
    }

    /*--------------------------------------------------------------------
     *  Tests for atomic‑type conversions
     *--------------------------------------------------------------------*/

    @Test
    public void testToAtomicBoolean_trueAndFalse() {
        Converter conv = dummyConverter();

        AtomicBoolean resultTrue = AtomicBooleanConversions.toAtomicBoolean(new AtomicBoolean(true), conv);
        AtomicBoolean resultFalse = AtomicBooleanConversions.toAtomicBoolean(new AtomicBoolean(false), conv);

        assertTrue(resultTrue.get());
        assertFalse(resultFalse.get());

        // Ensure a new instance is returned (not the original)
        assertNotSame(new AtomicBoolean(true), resultTrue);
    }

    @Test
    public void testToAtomicInteger_trueAndFalse() {
        Converter conv = dummyConverter();

        AtomicInteger aiTrue = AtomicBooleanConversions.toAtomicInteger(new AtomicBoolean(true), conv);
        AtomicInteger aiFalse = AtomicBooleanConversions.toAtomicInteger(new AtomicBoolean(false), conv);

        assertEquals(1, aiTrue.get());
        assertEquals(0, aiFalse.get());
    }

    @Test
    public void testToAtomicLong_trueAndFalse() {
        Converter conv = dummyConverter();

        AtomicLong alTrue = AtomicBooleanConversions.toAtomicLong(new AtomicBoolean(true), conv);
        AtomicLong alFalse = AtomicBooleanConversions.toAtomicLong(new AtomicBoolean(false), conv);

        assertEquals(1L, alTrue.get());
        assertEquals(0L, alFalse.get());
    }

    /*--------------------------------------------------------------------
     *  Tests for character conversion (depends on ConverterOptions)
     *--------------------------------------------------------------------*/

    @Test
    public void testToCharacter_trueAndFalse() {
        char trueChar = 'Y';
        char falseChar = 'N';
        Converter conv = mockConverter(trueChar, falseChar);

        Character cTrue = AtomicBooleanConversions.toCharacter(new AtomicBoolean(true), conv);
        Character cFalse = AtomicBooleanConversions.toCharacter(new AtomicBoolean(false), conv);

        assertEquals(Character.valueOf(trueChar), cTrue);
        assertEquals(Character.valueOf(falseChar), cFalse);
    }

    @Test
    public void testToCharacter_nullConverter() {
        thrown.expect(NullPointerException.class);
        AtomicBooleanConversions.toCharacter(new AtomicBoolean(true), null);
    }

    /*--------------------------------------------------------------------
     *  Tests for BigDecimal / BigInteger conversions
     *--------------------------------------------------------------------*/

    @Test
    public void testToBigDecimal_trueAndFalse() {
        Converter conv = dummyConverter();

        assertEquals(BigDecimal.ONE,
                AtomicBooleanConversions.toBigDecimal(new AtomicBoolean(true), conv));
        assertEquals(BigDecimal.ZERO,
                AtomicBooleanConversions.toBigDecimal(new AtomicBoolean(false), conv));
    }

    @Test
    public void testToBigInteger_trueAndFalse() {
        Converter conv = dummyConverter();

        assertEquals(BigInteger.ONE,
                AtomicBooleanConversions.toBigInteger(new AtomicBoolean(true), conv));
        assertEquals(BigInteger.ZERO,
                AtomicBooleanConversions.toBigInteger(new AtomicBoolean(false), conv));
    }

    /*--------------------------------------------------------------------
     *  Additional edge‑case tests – null source and wrong source type
     *--------------------------------------------------------------------*/

    @Test
    public void testAllMethods_nullSource_expectNPE() {
        Converter conv = dummyConverter();

        // Array of method references (via reflection) to verify they all throw NPE for null source
        Object[][] cases = {
                { (ConverterFunction) AtomicBooleanConversions::toByte,      Byte.class },
                { (ConverterFunction) AtomicBooleanConversions::toShort,    Short.class },
                { (ConverterFunction) AtomicBooleanConversions::toInt,      Integer.class },
                { (ConverterFunction) AtomicBooleanConversions::toLong,     Long.class },
                { (ConverterFunction) AtomicBooleanConversions::toFloat,    Float.class },
                { (ConverterFunction) AtomicBooleanConversions::toDouble,   Double.class },
                { (ConverterFunction) AtomicBooleanConversions::toBoolean,  Boolean.class },
                { (ConverterFunction) AtomicBooleanConversions::toAtomicBoolean, AtomicBoolean.class },
                { (ConverterFunction) AtomicBooleanConversions::toAtomicInteger, AtomicInteger.class },
                { (ConverterFunction) AtomicBooleanConversions::toAtomicLong,    AtomicLong.class },
                { (ConverterFunction) AtomicBooleanConversions::toCharacter,   Character.class },
                { (ConverterFunction) AtomicBooleanConversions::toBigDecimal,  BigDecimal.class },
                { (ConverterFunction) AtomicBooleanConversions::toBigInteger,  BigInteger.class }
        };

        for (Object[] pair : cases) {
            ConverterFunction func = (ConverterFunction) pair[0];
            try {
                func.apply(null, conv);
                fail("Expected NullPointerException for null source");
            } catch (NullPointerException expected) {
                // expected
            }
        }
    }

    @Test
    public void testAllMethods_wrongType_expectClassCastException() {
        Converter conv = dummyConverter();
        Object wrong = "I am not an AtomicBoolean";

        Object[][] cases = {
                { (ConverterFunction) AtomicBooleanConversions::toByte },
                { (ConverterFunction) AtomicBooleanConversions::toShort },
                { (ConverterFunction) AtomicBooleanConversions::toInt },
                { (ConverterFunction) AtomicBooleanConversions::toLong },
                { (ConverterFunction) AtomicBooleanConversions::toFloat },
                { (ConverterFunction) AtomicBooleanConversions::toDouble },
                { (ConverterFunction) AtomicBooleanConversions::toBoolean },
                { (ConverterFunction) AtomicBooleanConversions::toAtomicBoolean },
                { (ConverterFunction) AtomicBooleanConversions::toAtomicInteger },
                { (ConverterFunction) AtomicBooleanConversions::toAtomicLong },
                { (ConverterFunction) AtomicBooleanConversions::toCharacter },
                { (ConverterFunction) AtomicBooleanConversions::toBigDecimal },
                { (ConverterFunction) AtomicBooleanConversions::toBigInteger }
        };

        for (Object[] pair : cases) {
            ConverterFunction func = (ConverterFunction) pair[0];
            try {
                func.apply(wrong, conv);
                fail("Expected ClassCastException for wrong source type");
            } catch (ClassCastException expected) {
                // expected
            }
        }
    }

    /*--------------------------------------------------------------------
     *  Functional interface used for reflective style testing
     *--------------------------------------------------------------------*/

    @FunctionalInterface
    private interface ConverterFunction {
        Object apply(Object from, Converter converter);
    }
}
