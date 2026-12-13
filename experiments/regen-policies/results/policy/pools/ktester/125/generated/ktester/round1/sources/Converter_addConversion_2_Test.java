package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.Convert;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

class Converter_addConversion_2_Test {

    /**
     * Holds the conversion that was registered before each test, so it can be restored afterwards.
     */
    private Convert<?> previousConversion;

    /**
     * Simple placeholder class used as a custom conversion target.
     */
    private static final class DummyTarget {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Capture any conversion that might already be registered for the test pair.
        // The first call to {@code addConversion} returns the previously‑registered conversion,
        // so we invoke it with a no‑op lambda and immediately restore the original conversion.
        previousConversion = Converter.addConversion(String.class, DummyTarget.class, (src, conv) -> null);
        // Restore the original conversion (if any) so the test starts with a clean state.
        if (previousConversion != null) {
            Converter.addConversion(String.class, DummyTarget.class, (Convert<DummyTarget>) previousConversion);
        }
    }

    @AfterEach
    void teardownAfterEach() {
        // Remove the test conversion and restore the original one (if it existed).
        Convert<?> current = Converter.addConversion(String.class, DummyTarget.class, (src, conv) -> null);
        if (previousConversion != null) {
            Converter.addConversion(String.class, DummyTarget.class, (Convert<DummyTarget>) previousConversion);
        }
    }

    /**
     * Utility to safely remove a conversion after a test that used a custom pair.
     * It replaces the conversion with a no‑op lambda and discards the returned previous value.
     */
    private static void removeConversion(Class<?> source, Class<?> target) {
        Converter.addConversion(source, target, (src, conv) -> null);
    }

    @Test
    void addConversionRegistersAndReturnsNullWhenNoPriorConversion() {
        // Register a new conversion; there should be no prior conversion for this pair.
        Convert<DummyTarget> conversion = (src, conv) -> new DummyTarget();
        Convert<?> returned = Converter.addConversion(String.class, DummyTarget.class, conversion);
        assertNull(returned, "When no conversion existed previously, addConversion should return null.");
        // Verify that the conversion is actually used by the static convert method.
        Object result = Converter.convert("any string", DummyTarget.class);
        assertNotNull(result, "Conversion should produce a non‑null DummyTarget instance.");
        assertTrue(result instanceof DummyTarget, "Result should be of type DummyTarget.");
    }

    @Test
    void addConversionReplacesExistingAndReturnsPrevious() {
        // First conversion (will be the "previous" one).
        Convert<DummyTarget> first = (src, conv) -> new DummyTarget();
        Converter.addConversion(String.class, DummyTarget.class, first);
        // Second conversion – should replace the first and return it.
        Convert<DummyTarget> second = (src, conv) -> new DummyTarget();
        Convert<?> returned = Converter.addConversion(String.class, DummyTarget.class, second);
        assertNotNull(returned, "Replacing an existing conversion should return the previous one.");
        assertSame(first, returned, "The returned conversion should be the one that was previously registered.");
        // Verify that the new conversion is now in effect.
        Object result = Converter.convert("test", DummyTarget.class);
        assertNotNull(result, "Result after replacement should still be non‑null.");
        assertTrue(result instanceof DummyTarget, "Result should be an instance of DummyTarget.");
    }

    @Test
    void addConversionNullSourceThrows() {
        assertThrows(NullPointerException.class, () -> Converter.addConversion(null, Integer.class, (src, conv) -> Integer.parseInt((String) src)), "Null source class should cause NullPointerException");
    }

    @Test
    void addConversionNullTargetThrows() {
        assertThrows(NullPointerException.class, () -> Converter.addConversion(String.class, null, (src, conv) -> Integer.parseInt((String) src)), "Null target class should cause NullPointerException");
    }

    @Test
    void addConversionNullFunctionThrows() {
        assertThrows(NullPointerException.class, () -> Converter.addConversion(String.class, Integer.class, null), "Null conversion function should cause NullPointerException");
    }

    @Test
    void addConversionSelfConversionReturnsNullWhenNoPrior() {
        Convert<Integer> identity = (src, conv) -> (Integer) src;
        Convert<?> returned = Converter.addConversion(Integer.class, Integer.class, identity);
        assertNull(returned, "Self‑conversion with no prior entry should return null");
        // Verify that the conversion is used.
        Integer result = Converter.convert(42, Integer.class);
        assertEquals(42, result);
    }

    @Test
    void addConversionSelfConversionReplacement() {
        Convert<Integer> first = (src, conv) -> (Integer) src;
        Converter.addConversion(Integer.class, Integer.class, first);
        Convert<Integer> second = (src, conv) -> ((Integer) src) + 1;
        Convert<?> returned = Converter.addConversion(Integer.class, Integer.class, second);
        assertSame(first, returned, "Replacing self‑conversion should return the previous conversion");
        Integer result = Converter.convert(10, Integer.class);
        assertEquals(11, result);
    }

    @Test
    void addConversionDistinctTargetForSameSource() {
        // Ensure a conversion for String→Integer exists for the test.
        Convert<Integer> intConv = (src, conv) -> Integer.parseInt((String) src);
        Converter.addConversion(String.class, Integer.class, intConv);
        // Now add a distinct target (String→Long) – should return null.
        Convert<Long> longConv = (src, conv) -> Long.parseLong((String) src);
        Convert<?> returned = Converter.addConversion(String.class, Long.class, longConv);
        assertNull(returned, "Distinct target for same source should return null");
        Long result = Converter.convert("12345", Long.class);
        assertEquals(12345L, result);
    }

    @Test
    void addConversionDistinctSourceForSameTarget() {
        // Ensure a conversion for String→Integer exists for the test.
        Convert<Integer> stringConv = (src, conv) -> Integer.parseInt((String) src);
        Converter.addConversion(String.class, Integer.class, stringConv);
        // Now add a distinct source (Double→Integer) – should return null.
        Convert<Integer> doubleConv = (src, conv) -> ((Double) src).intValue();
        Convert<?> returned = Converter.addConversion(Double.class, Integer.class, doubleConv);
        assertNull(returned, "Distinct source for same target should return null");
        Integer result = Converter.convert(12.7, Integer.class);
        assertEquals(12, result);
    }

    @Test
    void addConversionOverwriteThirdFunctionReturnsPrevious() {
        // First registration
        Convert<Integer> first = (src, conv) -> Integer.parseInt((String) src);
        Converter.addConversion(String.class, Integer.class, first);
        // Second registration
        Convert<Integer> second = (src, conv) -> Integer.valueOf(((String) src).length());
        Converter.addConversion(String.class, Integer.class, second);
        // Third registration – should return the second conversion.
        Convert<Integer> third = (src, conv) -> 0;
        Convert<?> returned = Converter.addConversion(String.class, Integer.class, third);
        assertSame(second, returned, "Third registration should return the second conversion");
        // Verify third is now active.
        Integer result = Converter.convert("any", Integer.class);
        assertEquals(0, result);
    }

    @Test
    void addConversionPrimitiveSourceConversion() {
        // Primitive source: int.class → String
        Convert<String> conversion = (src, conv) -> String.valueOf(src);
        Convert<?> returned = Converter.addConversion(int.class, String.class, conversion);
        assertNull(returned, "First registration for primitive source should return null");
        String result = Converter.convert(123, String.class);
        assertEquals("123", result);
    }

    @Test
    void addConversionWrapperSourceConversion() {
        // Wrapper source: Integer.class → String
        Convert<String> conversion = (src, conv) -> "num:" + src;
        Convert<?> returned = Converter.addConversion(Integer.class, String.class, conversion);
        assertNull(returned, "First registration for wrapper source should return null");
        String result = Converter.convert(77, String.class);
        assertEquals("num:77", result);
    }

    @Test
    void addConversionArraySourceConversion() {
        // Source: String[] → List
        Convert<List<String>> conversion = (src, conv) -> Arrays.asList((String[]) src);
        Convert<?> returned = Converter.addConversion(String[].class, List.class, conversion);
        assertNull(returned, "Array source conversion should return null for first registration");
        List<String> list = Converter.convert(new String[] { "a", "b" }, List.class);
        assertEquals(Arrays.asList("a", "b"), list);
    }

    @Test
    void addConversionInterfaceSourceConversion() {
        // Source: List → String (concatenate)
        Convert<String> conversion = (src, conv) -> ((List<?>) src).stream().map(Object::toString).collect(Collectors.joining(","));
        Convert<?> returned = Converter.addConversion(List.class, String.class, conversion);
        assertNull(returned, "Interface source conversion should return null for first registration");
        String result = Converter.convert(Arrays.asList("x", "y", "z"), String.class);
        assertEquals("x,y,z", result);
    }

    @Test
    void addConversionAbstractTargetConversion() {
        // Target: AbstractList (we'll just return an anonymous subclass)
        Convert<AbstractList<?>> conversion = (src, conv) -> new AbstractList<Object>() {

            private final List<Object> backing = new ArrayList<>((Collection<?>) src);

            @Override
            public Object get(int index) {
                return backing.get(index);
            }

            @Override
            public int size() {
                return backing.size();
            }
        };
        Convert<?> returned = Converter.addConversion(String.class, AbstractList.class, conversion);
        assertNull(returned, "Abstract target conversion should return null for first registration");
        AbstractList<?> list = Converter.convert(Arrays.asList(1, 2, 3), AbstractList.class);
        assertEquals(3, list.size());
        assertEquals(2, list.get(1));
    }

    @Test
    void addConversionVoidSourceThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> Converter.addConversion(void.class, Integer.class, (src, conv) -> 0), "void as source should cause IllegalArgumentException");
    }

    @Test
    void addConversionVoidTargetThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> Converter.addConversion(String.class, void.class, (src, conv) -> null), "void as target should cause IllegalArgumentException");
    }

    @Test
    void addConversionNonConvertFunctionThrowsClassCastException() throws Exception {
        // Use reflection to bypass compile‑time type checking.
        Method method = Converter.class.getMethod("addConversion", Class.class, Class.class, Convert.class);
        // does not implement Convert
        Object notAConvert = new Object();
        InvocationTargetException ite = assertThrows(InvocationTargetException.class, () -> method.invoke(null, String.class, Integer.class, notAConvert), "Passing a non‑Convert object via reflection should result in an exception");
        assertTrue(ite.getCause() instanceof ClassCastException, "Root cause should be ClassCastException");
    }

    @Test
    void addConversionPrimitiveArraySourceThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> Converter.addConversion(int[].class, List.class, (src, conv) -> Collections.emptyList()), "Primitive array as source should be rejected");
    }

    @Test
    void addConversionPrimitiveArrayTargetThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> Converter.addConversion(List.class, int[].class, (src, conv) -> new int[0]), "Primitive array as target should be rejected");
    }

    @Test
    void addConversionConcurrentRegistrationFirstThreadReturnsNullSecondGetsPrevious() throws Exception {
        final Class<?> source = Double.class;
        final Class<?> target = String.class;
        // Clean any previous registration for this pair.
        Converter.addConversion(source, target, (src, conv) -> null);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        Callable<Convert<?>> task1 = () -> {
            ready.countDown();
            start.await();
            return Converter.addConversion(source, target, (src, conv) -> "first:" + src);
        };
        Callable<Convert<?>> task2 = () -> {
            ready.countDown();
            start.await();
            return Converter.addConversion(source, target, (src, conv) -> "second:" + src);
        };
        Future<Convert<?>> f1 = executor.submit(task1);
        Future<Convert<?>> f2 = executor.submit(task2);
        // Wait until both threads are ready, then let them race.
        ready.await();
        start.countDown();
        Convert<?> r1 = f1.get();
        Convert<?> r2 = f2.get();
        // Exactly one of the returns must be null (the thread that succeeded first)
        // and the other must be the conversion that the first thread stored.
        assertTrue((r1 == null && r2 != null) || (r1 != null && r2 == null), "One thread should receive null, the other the previously stored conversion");
        // Verify that the stored conversion works (use whichever returned non‑null as the previous)
        String result = Converter.convert(3.14, String.class);
        assertTrue(result.startsWith("first:") || result.startsWith("second:"), "Stored conversion should produce a string prefixed by the winning thread");
        executor.shutdownNow();
    }
}
