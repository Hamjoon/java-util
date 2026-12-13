import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class Converter_convert_Test {

    /**
     * Mocked options that the {@link Converter} will receive.
     */
    @Mock
//     private ConverterOptions mockOptions;

    /**
     * Instance under test.
     */
//     private Converter converter;

    class MyArrayList<E> extends ArrayList<E> {
    }

//     class MyArrayList<E> extends ArrayList<E> {
    }

//     class MyArrayList<E> extends ArrayList<E> {
    }

    /**
     * Per‑test initialisation – create a fresh {@link Converter} with a clean mock.
     */
    @BeforeEach
    void setupBeforeEach() {
        // The Converter constructor copies any user‑provided overrides.
        // Provide an empty map so the default conversion database is used.
        when(mockOptions.getConverterOverrides()).thenReturn(Collections.emptyMap());
        // Other option methods (e.g., getCharset(), getZoneId(), etc.) are not needed for the
        // basic conversion tests; Mockito returns null by default, which matches the real
        // implementation’s behaviour for “no custom option”.
//         converter = new Converter(mockOptions);
    }

    /**
     * Per‑test cleanup – reset the mock and discard the instance.
     */
    @AfterEach
    void teardownAfterEach() {
        reset(mockOptions);
        converter = null;
    }

    /**
     * Helper to obtain the private {@code UNSUPPORTED} sentinel.
     */
//     private static Convert<?> getUnsupportedSentinel() {
//         try {
//             Field f = Converter.class.getDeclaredField("UNSUPPORTED");
//             f.setAccessible(true);
//             @SuppressWarnings("unchecked")
//             Convert<?> sentinel = ((Convert<?>) (f.get(null)));
//             return sentinel;
//         } catch (Exception e) {
//             throw new RuntimeException(e);
//         }
//     }

    /**
     * Helper to create a map entry used as a key in the conversion DBs.
     */
//     private static Map.Entry<Class<?>, Class<?>> pair(Class<?> source, Class<?> target) {
//         try {
//             Method m = Converter.class.getDeclaredMethod("pair", Class.class, Class.class);
//             m.setAccessible(true);
//             @SuppressWarnings("unchecked")
//             Map.Entry<Class<?>, Class<?>> entry = ((Map.Entry<Class<?>, Class<?>>) (m.invoke(null, source, target)));
//             return entry;
//         } catch (Exception e) {
//             throw new RuntimeException(e);
//         }
//     }

    /**
     * Helper to obtain the private static conversion DB.
     */
//     @SuppressWarnings("unchecked")
//     private static Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> getFactoryConversionDb() {
//         try {
//             Field f = Converter.class.getDeclaredField("CONVERSION_DB");
//             f.setAccessible(true);
//             return ((Map<Map.Entry<Class<?>, Class<?>>, Convert<?>>) (f.get(null)));
//         } catch (Exception e) {
//             throw new RuntimeException(e);
//         }
//     }

    @Test
    @DisplayName("Null target type")
    void testNullTargetType() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> converter.convert("any", null));
        assertEquals("toType cannot be null", ex.getMessage());
    }

    @Test
    @DisplayName("Null source object")
    void testNullSourceObject() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> converter.convert(null, String.class));
        assertTrue(ex.getMessage().contains("Unsupported conversion"));
    }

    @Test
    @DisplayName("Primitive target conversion (wrapper promotion)")
    void testPrimitiveTargetPromotion() {
        Integer result = converter.convert(5, int.class);
        assertEquals(5, result);
    }

    @Test
    @DisplayName("User‑defined conversion (supported)")
    void testUserDefinedSupportedConversion() {
        // Register a simple String → Integer conversion
        converter.addConversion(String.class, Integer.class, (obj, c) -> Integer.valueOf(((String) (obj))));
        Integer result = converter.convert("123", Integer.class);
        assertEquals(123, result);
    }

//     @Test
//     @DisplayName("User‑defined conversion (unsupported placeholder)")
//     void testUserDefinedUnsupportedPlaceholder() {
//         // Add the UNSUPPORTED sentinel for String → Long in USER_DB
//         Convert<?> sentinel = getUnsupportedSentinel();
//         converter.addConversion(String.class, Long.class, sentinel);
//         // Ensure the factory also does NOT have a conversion for this pair
//         Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> factoryDb = getFactoryConversionDb();
//         Map.Entry<Class<?>, Class<?>> key = pair(String.class, Long.class);
//         Convert<?> original = factoryDb.remove(key);
//         try {
//             IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> converter.convert("abc", Long.class));
//             assertTrue(ex.getMessage().contains("Unsupported conversion"));
//         } finally {
//             if (original != null) {
//                 factoryDb.put(key, original);
//             }
//         }
//     }

    @Test
    @DisplayName("Factory conversion (supported)")
    void testFactorySupportedConversion() {
        Boolean result = converter.convert("true", Boolean.class);
        assertTrue(result);
    }

//     @Test
//     @DisplayName("Factory conversion (unsupported placeholder)")
//     void testFactoryUnsupportedPlaceholder() {
//         // Insert the UNSUPPORTED sentinel for String → Float into the static DB
//         Convert<?> sentinel = getUnsupportedSentinel();
//         Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> factoryDb = getFactoryConversionDb();
//         Map.Entry<Class<?>, Class<?>> key = pair(String.class, Float.class);
//         Convert<?> original = factoryDb.put(key, sentinel);
//         try {
//             IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> converter.convert("xyz", Float.class));
//             assertTrue(ex.getMessage().contains("Unsupported conversion"));
//         } finally {
//             if (original != null) {
//                 factoryDb.put(key, original);
//             } else {
//                 factoryDb.remove(key);
//             }
//         }
//     }

//     @Test
//     @DisplayName("Inherited conversion with direct support (no addConversion)")
//     void testInheritedDirectSupported() {
//         // Spy the converter so we can control isDirectConversionSupportedFor
//         Converter spy = spy(converter);
//         when(spy.isDirectConversionSupportedFor(ArrayList.class, List.class)).thenReturn(true);
//         List<Integer> src = new ArrayList<>(Arrays.asList(1, 2, 3));
//         List<Integer> result = spy.convert(src, List.class);
//         assertSame(src, result);
//         verify(spy, never()).addConversion(any(), any(), any());
//     }

//     @Test
//     @DisplayName("Inherited conversion without direct support (addConversion invoked)")
//     void testInheritedWithoutDirectSupport() {
//         Converter spy = spy(converter);
//         when(spy.isDirectConversionSupportedFor(HashSet.class, Collection.class)).thenReturn(false);
//         Set<String> src = new HashSet<>(Arrays.asList("a", "b"));
//         Collection<String> result = spy.convert(src, Collection.class);
//         assertSame(src, result);
//         // Verify that the conversion was cached for future calls
//         verify(spy, times(1)).addConversion(eq(HashSet.class), eq(Collection.class), any());
//     }

//     @Test
//     @DisplayName("Unsupported conversion (no match)")
//     void testUnsupportedConversion() {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> converter.convert("some text", LocalDate.class));
//         assertTrue(ex.getMessage().contains("Unsupported conversion"));
//     }

    @Test
    @DisplayName("Identity conversion (same type)")
    void testIdentityConversion() {
        String src = "identity";
        String result = converter.convert(src, String.class);
        assertSame(src, result);
    }

    @Test
    @DisplayName("Primitive wrapper target conversion (no promotion needed)")
    void testPrimitiveWrapperTarget() {
        Integer src = 10;
        Integer result = converter.convert(src, Integer.class);
        assertSame(src, result);
    }

    @Test
    @DisplayName("User‑defined conversion overrides factory conversion")
    void testUserOverridesFactory() {
        // User conversion that always returns 999
        converter.addConversion(String.class, Integer.class, (obj, c) -> 999);
        Integer result = converter.convert("override", Integer.class);
        assertEquals(999, result);
    }

//     @Test
//     @DisplayName("User UNSUPPORTED sentinel falls back to factory conversion")
//     void testUserUnsupportedFallsBackToFactory() {
//         // Add UNSUPPORTED sentinel for String → Boolean in USER_DB
//         Convert<?> sentinel = getUnsupportedSentinel();
//         converter.addConversion(String.class, Boolean.class, sentinel);
//         Boolean result = converter.convert("true", Boolean.class);
//         assertTrue(result);
//     }

    @Test
    @DisplayName("Null source with primitive target type")
    void testNullSourcePrimitiveTarget() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> converter.convert(null, int.class));
        assertEquals("Unsupported conversion, source type [null] target type 'int'", ex.getMessage());
    }

//     @Test
//     @DisplayName("Inherited conversion from subclass of subclass (caching verification)")
//     void testInheritedCachingWithSubclass() {
//         // Custom subclass for the test
//         class MyArrayList<E> extends ArrayList<E> {
//         }
//         Converter spy = spy(converter);
//         when(spy.isDirectConversionSupportedFor(MyArrayList.class, List.class)).thenReturn(false);
//         MyArrayList<String> src = new MyArrayList<>();
//         src.add("x");
//         List<String> result = spy.convert(src, List.class);
//         assertSame(src, result);
//         verify(spy, times(1)).addConversion(eq(MyArrayList.class), eq(List.class), any());
//     }

    @Test
    @DisplayName("Null source with wrapper target type")
    void testNullSourceWrapperTarget() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> converter.convert(null, Integer.class));
        assertEquals("Unsupported conversion, source type [null] target type 'Integer'", ex.getMessage());
    }
}