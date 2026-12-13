import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Converter_convert2AtomicBoolean_Test {

    /**
     * Keep a reference to the original singleton so we can restore it after each test.
     */
//     private static Converter originalInstance;

    /**
     * Mock that will replace the singleton during a test.
     */
    @Mock
//     private Converter mockInstance;

    class LocalCustomBooleanHolder {
    }

    /**
     * Simple holder class used in a few tests.
     */
    class CustomBooleanHolder {
    }

//     class LocalCustomBooleanHolder {
    }

    /**
     * Store the original value of the static field before any test runs.
     */
    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Preserve the original singleton instance.
//         originalInstance = Converter.instance;
    }

    /**
     * Replace the static {@code Converter.instance} with a Mockito mock before each test.
     */
    @BeforeEach
    void setupBeforeEach() throws Exception {
//         Field instanceField = Converter.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        instanceField.set(null, mockInstance);
    }

    /**
     * After each test restore the original singleton so other tests are not affected.
     */
    @AfterEach
    void teardownAfterEach() throws Exception {
//         Field instanceField = Converter.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        instanceField.set(null, originalInstance);
        // Reset mock interactions for safety.
//         Mockito.reset(mockInstance);
    }

    /**
     * Provides inputs that should be interpreted as **true** by the real converter.
     */
    private static Stream<Arguments> trueValuesProvider() {
        return Stream.of(Arguments.of(true, true, "Boolean true"), Arguments.of("TrUe", true, "String \"TrUe\" (case‑insensitive)"), Arguments.of(42, true, "Integer non‑zero"), Arguments.of(0.75, true, "Double non‑zero"), Arguments.of(new AtomicBoolean(true), true, "Existing AtomicBoolean true"));
    }

    /**
     * Provides inputs that should be interpreted as **false** by the real converter.
     */
    private static Stream<Arguments> falseValuesProvider() {
        return Stream.of(Arguments.of(false, false, "Boolean false"), Arguments.of("fAlSe", false, "String \"fAlSe\" (case‑insensitive)"), Arguments.of(0, false, "Integer zero"), Arguments.of(0.0, false, "Double zero"), Arguments.of(new AtomicBoolean(false), false, "Existing AtomicBoolean false"));
    }

    /**
     * Helper that swaps the static {@code Converter.instance} with a *real* instance for the duration
     * of the supplied {@code Executable}. The original mock is restored afterwards.
     */
//     private void withRealConverter(Executable testBody) throws Exception {
//         // Save current (mock) instance
//         Field instanceField = Converter.class.getDeclaredField("instance");
//         instanceField.setAccessible(true);
//         Object saved = instanceField.get(null);
//         // Install a fresh real Converter
//         Converter real = new Converter(new DefaultConverterOptions());
//         instanceField.set(null, real);
//         try {
//             testBody.execute();
//         } finally {
//             // Restore whatever was there before (normally the mock)
//             instanceField.set(null, saved);
//         }
//     }

//     @Test
//     void convert2AtomicBoolean_nullInput_returnsFalseAtomicBoolean() {
//         // GIVEN – a null argument (no special setup required)
//         // WHEN
//         AtomicBoolean result = Converter.convert2AtomicBoolean(null);
//         // THEN
//         assertNotNull(result, "Result should never be null");
//         assertFalse(result.get(), "AtomicBoolean should be false for null input");
//         // Verify that the mock instance was never consulted.
//         verifyNoInteractions(mockInstance);
//     }

//     @Test
//     void convert2AtomicBoolean_nonNullInput_delegatesToInstanceConvert() {
//         // GIVEN
//         Object source = "any non‑null value";
//         AtomicBoolean expected = new AtomicBoolean(true);
//         when(mockInstance.convert(source, AtomicBoolean.class)).thenReturn(expected);
//         // WHEN
//         AtomicBoolean actual = Converter.convert2AtomicBoolean(source);
//         // THEN
//         assertSame(expected, actual, "The returned AtomicBoolean should be the one provided by the mock");
//         verify(mockInstance, times(1)).convert(source, AtomicBoolean.class);
//     }

//     @ParameterizedTest(name = "{2}")
//     @MethodSource("trueValuesProvider")
//     void convert2AtomicBoolean_realConversion_trueValues(Object input, boolean expectedValue, String description) throws Exception {
//         withRealConverter(() -> {
//             AtomicBoolean result = Converter.convert2AtomicBoolean(input);
//             assertNotNull(result, "Result must not be null for input: " + description);
//             assertEquals(expectedValue, result.get(), () -> "Expected true for input: " + description);
//         });
//     }

//     @ParameterizedTest(name = "{2}")
//     @MethodSource("falseValuesProvider")
//     void convert2AtomicBoolean_realConversion_falseValues(Object input, boolean expectedValue, String description) throws Exception {
//         withRealConverter(() -> {
//             AtomicBoolean result = Converter.convert2AtomicBoolean(input);
//             assertNotNull(result, "Result must not be null for input: " + description);
//             assertEquals(expectedValue, result.get(), () -> "Expected false for input: " + description);
//         });
//     }

//     @Test
//     void convert2AtomicBoolean_unsupportedObject_returnsFalseAtomicBoolean() throws Exception {
//         Object source = new Object();
//         withRealConverter(() -> {
//             AtomicBoolean result = Converter.convert2AtomicBoolean(source);
//             assertNotNull(result, "Result must never be null");
//             assertFalse(result.get(), "Unsupported type should yield false");
//         });
//     }

//     @Test
//     void convert2AtomicBoolean_invalidString_throwsIllegalArgumentException() throws Exception {
//         withRealConverter(() -> {
//             assertThrows(IllegalArgumentException.class, () -> Converter.convert2AtomicBoolean("yes"), "String \"yes\" is not a recognised boolean");
//             assertThrows(IllegalArgumentException.class, () -> Converter.convert2AtomicBoolean(""), "Empty string should trigger IllegalArgumentException");
//         });
//     }

//     @Test
//     void convert2AtomicBoolean_nanDouble_throwsIllegalArgumentException() throws Exception {
//         withRealConverter(() -> {
//             assertThrows(IllegalArgumentException.class, () -> Converter.convert2AtomicBoolean(Double.NaN), "NaN Double should cause IllegalArgumentException");
//         });
//     }

//     @Test
//     void convert2AtomicBoolean_unsupportedCollection_throwsIllegalArgumentException() throws Exception {
//         withRealConverter(() -> {
//             List<Integer> list = List.of(1, 2, 3);
//             assertThrows(IllegalArgumentException.class, () -> Converter.convert2AtomicBoolean(list), "A List cannot be converted to AtomicBoolean");
//         });
//     }

    /**
     * Simulates a user‑defined conversion that returns a non‑AtomicBoolean type.
     * The generic {@code convert} method will attempt to cast the result to
     * {@code AtomicBoolean} and therefore a {@link ClassCastException} is expected.
     */
//     @Test
//     void convert2AtomicBoolean_customObject_causesClassCastException() {
//         // Arrange – a dummy custom class (local to avoid name clash)
//         class LocalCustomBooleanHolder {
//         }
//         LocalCustomBooleanHolder custom = new LocalCustomBooleanHolder();
//         // Mock the underlying convert call to return a String (wrong type)
//         when(mockInstance.convert(custom, AtomicBoolean.class)).thenReturn(((AtomicBoolean) (Object) ("not an atomic")));
//         // Act & Assert
//         assertThrows(ClassCastException.class, () -> Converter.convert2AtomicBoolean(custom), "Returning a non‑AtomicBoolean should result in ClassCastException");
//     }

    /**
     * Simulates a conversion function that erroneously returns {@code null}.
     * The static method will forward the {@code null} value; accessing {@code get()}
     * on the result therefore throws a {@link NullPointerException}.
     */
//     @Test
//     void convert2AtomicBoolean_nullReturningObject_throwsNullPointerException() {
//         // Arrange – a placeholder object whose conversion returns null
//         Object nullReturningObject = new Object();
//         when(mockInstance.convert(nullReturningObject, AtomicBoolean.class)).thenReturn(null);
//         // Act
//         AtomicBoolean result = Converter.convert2AtomicBoolean(nullReturningObject);
//         // Assert – the method itself returns null, and any use triggers NPE
//         assertNull(result, "Conversion returning null should propagate null");
//         assertThrows(NullPointerException.class, result::get, "Calling get() on a null AtomicBoolean should throw NullPointerException");
//     }
}