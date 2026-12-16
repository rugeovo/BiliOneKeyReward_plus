package github.rugeovo.bilionekeyreward;

import org.junit.jupiter.api.Test;
import org.yaml.snakeyaml.Yaml;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipFile;
import static org.junit.jupiter.api.Assertions.*;

class StatusConfigTest {
    @Test void packagedScriptsAreIndependent() throws Exception {
        try (var jar = new ZipFile(System.getProperty("pluginJar"))) {
            Map<String, Object> root = new Yaml().load(jar.getInputStream(jar.getEntry("config.yml")));
            check(root, "biliLogin.loginPoll.pollAction.actions",
                    Set.of("expired", "waiting", "scanned", "success"));
            check(root, "bvids.BV17L411J7HD.deny",
                    Set.of("received", "attention", "coin", "dislike", "favorite", "like"));
        }
    }

    private void check(Map<?, ?> section, String path, Set<String> keys) {
        for (String key : path.split("[.]")) section = (Map<?, ?>) section.get(key);
        assertEquals(keys, section.keySet());
        for (Object script : section.values()) {
            assertTrue(script instanceof String s && !s.isBlank() && !s.contains("case &"));
        }
    }
}
