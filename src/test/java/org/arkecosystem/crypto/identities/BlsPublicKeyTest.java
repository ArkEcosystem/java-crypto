package org.arkecosystem.crypto.identities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.arkecosystem.crypto.transactions.FixtureLoader;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledForJreRange;
import org.junit.jupiter.api.condition.EnabledOnJre;
import org.junit.jupiter.api.condition.JRE;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

class BlsPublicKeyTest {
    private static final String MNEMONIC =
            "jealous flee math risk vacuum attack borrow merge suggest unique ankle amount section they secret symbol salon afford luxury mass adapt key impulse want";

    @ParameterizedTest(name = "{0}")
    @MethodSource("mainsailVectors")
    @EnabledForJreRange(min = JRE.JAVA_11)
    void derivesTheSameKeyAsMainsail(String language, String mnemonic, String publicKey) {
        assertEquals(publicKey, BlsPublicKey.fromPassphrase(mnemonic));
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "this is a top secret passphrase",
                // 24 words plus a trailing space
                MNEMONIC + " ",
                // 24 words with a double space
                "jealous  flee math risk vacuum attack borrow merge suggest unique ankle amount section they secret symbol salon afford luxury mass adapt key impulse want",
                "",
            })
    void rejectsPassphrasesThatAreNotMnemonics(String passphrase) {
        assertThrows(IllegalArgumentException.class, () -> BlsPublicKey.fromPassphrase(passphrase));
    }

    @Test
    void rejectsANullPassphrase() {
        assertThrows(NullPointerException.class, () -> BlsPublicKey.fromPassphrase(null));
    }

    @Test
    @EnabledOnJre(JRE.JAVA_8)
    void explainsThatBlstIsUnavailableOnJava8() {
        UnsupportedOperationException exception =
                assertThrows(
                        UnsupportedOperationException.class,
                        () -> BlsPublicKey.fromPassphrase(MNEMONIC));

        assertEquals(
                "Deriving a BLS public key requires Java 11+ and the foundation.icon:blst-java dependency",
                exception.getMessage());
    }

    @Test
    void explainsThatBlstIsMissingFromTheClasspath() throws Exception {
        URL classes = BlsPublicKey.class.getProtectionDomain().getCodeSource().getLocation();

        try (WithoutBlstClassLoader loader =
                new WithoutBlstClassLoader(classes, BlsPublicKey.class.getClassLoader())) {
            Method fromPassphrase =
                    loader.loadClass(BlsPublicKey.class.getName())
                            .getMethod("fromPassphrase", String.class);

            InvocationTargetException exception =
                    assertThrows(
                            InvocationTargetException.class,
                            () -> fromPassphrase.invoke(null, MNEMONIC));

            assertInstanceOf(UnsupportedOperationException.class, exception.getCause());
            assertInstanceOf(NoClassDefFoundError.class, exception.getCause().getCause());
        }
    }

    /** Loads the BLS identity classes itself and hides blst-java, as if it were not installed. */
    private static final class WithoutBlstClassLoader extends URLClassLoader {
        WithoutBlstClassLoader(URL classes, ClassLoader parent) {
            super(new URL[] {classes}, parent);
        }

        @Override
        protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
            synchronized (getClassLoadingLock(name)) {
                if (name.startsWith("supranational.")) {
                    throw new ClassNotFoundException(name);
                }

                if (!name.equals(BlsPublicKey.class.getName())
                        && !name.equals(BlstKeyDerivation.class.getName())) {
                    return super.loadClass(name, resolve);
                }

                Class<?> loaded = findLoadedClass(name);
                return loaded != null ? loaded : findClass(name);
            }
        }
    }

    static Stream<Arguments> mainsailVectors() {
        Map<String, Object> vectors = FixtureLoader.load("bls-keys");

        List<Arguments> arguments = new ArrayList<>();
        for (Map.Entry<String, Object> language : vectors.entrySet()) {
            for (Object vector : (List<?>) language.getValue()) {
                Map<?, ?> fields = (Map<?, ?>) vector;
                arguments.add(
                        Arguments.of(
                                language.getKey(),
                                fields.get("mnemonic"),
                                fields.get("validatorPublicKey").toString().substring(2)));
            }
        }
        return arguments.stream();
    }
}
