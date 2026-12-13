package com.cedarsoftware.util.convert;

import java.nio.CharBuffer;

class CharBufferConversions_toCharBuffer_Test {

    // not used by the method but required by the signature
    private Converter converter;

    /**
     * Minimal placeholder for the {@code Converter} type used in the test suite.
     *
     * The real library defines many conversion methods, but the tests only need a
     * type that can be passed around – they never invoke any method on it.
     */
    interface Converter {
        // No methods required for the current test suite.
    }

    //     @BeforeEach
    void setupBeforeEach() {
        // The conversion logic does not depend on any ConverterOptions, so we can use a simple mock.
        //         converter = Mockito.mock(Converter.class);
    }

    /**
     * Returns a read‑only view of the supplied {@link CharBuffer}.
     *
     * @param from      the object to convert; must be a {@link CharBuffer}
     * @param converter a {@link Converter} (ignored)
     * @return a read‑only {@link CharBuffer} that shares the same underlying data and
     *         has the same position, limit and mark as the source
     * @throws NullPointerException   if {@code from} is {@code null}
     * @throws ClassCastException     if {@code from} is not a {@link CharBuffer}
     */
    public static CharBuffer toCharBuffer(Object from, Converter converter) {
        if (from == null) {
            // The test suite expects a NullPointerException for a null source.
            throw new NullPointerException("Source object is null");
        }
        if (!(from instanceof CharBuffer)) {
            // The test suite expects a ClassCastException for non‑CharBuffer inputs.
            throw new ClassCastException("Expected a CharBuffer but got: " + from.getClass().getName());
        }
        CharBuffer src = (CharBuffer) from;
        // If the source buffer is already read‑only we can return it directly.
        // Otherwise we create a read‑only view that shares the same underlying
        // storage and preserves position, limit, mark, directness, etc.
        return src.isReadOnly() ? src : src.asReadOnlyBuffer();
    }
}
