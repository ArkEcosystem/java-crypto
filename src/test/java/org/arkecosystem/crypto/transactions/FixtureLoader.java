package org.arkecosystem.crypto.transactions;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Map;
import org.arkecosystem.crypto.transactions.types.Transaction;

public class FixtureLoader {

    private static String readFile(String path) throws IOException {
        ClassLoader classLoader = Transaction.class.getClassLoader();
        URL resource = classLoader.getResource(String.format("%s.json", path));
        return new String(
                Files.readAllBytes(Paths.get(resource.getPath())), StandardCharsets.UTF_8);
    }

    public static Map<String, Object> load(String path) {
        try {
            return new Gson()
                    .fromJson(readFile(path), new TypeToken<Map<String, Object>>() {}.getType());
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}
