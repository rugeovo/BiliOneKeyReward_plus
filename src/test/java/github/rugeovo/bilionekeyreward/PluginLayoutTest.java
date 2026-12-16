package github.rugeovo.bilionekeyreward;

import java.util.jar.JarFile;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PluginLayoutTest {
    @Test void pluginContainsEntrypointsButNoBuildTools() throws Exception {
        try (var jar = new JarFile(System.getProperty("pluginJar"))) {
            String root = "github/rugeovo/bilionekeyreward/";
            for (var name : new String[]{"BiliOneKeyReward", "command/Commands", "integration/intermenu/InterMenuIntegration", "integration/intermenu/LoginMenuListener",
                    "config/Settings", "integration/RewardPlaceholders", "auth/SessionEvents"}) {
                assertNotNull(jar.getEntry(root + name + ".class"), name);
            }
            assertNull(jar.getEntry("github/rugeovo/intermenu/api/InterMenuAPI.class"));
            assertNull(jar.getEntry(root + "integration/intermenu/QrItemProvider.class"));
            assertNull(jar.getEntry(root + "qr/QrItemFactoryKt.class"));
            var descriptor = new String(jar.getInputStream(jar.getEntry("plugin.yml")).readAllBytes());
            assertTrue(descriptor.lines().anyMatch(s -> s.startsWith("depend:") && s.contains("InterMenu")));
            assertTrue(jar.stream().noneMatch(e -> e.getName().startsWith(root + "pack/")
                    || e.getName().endsWith("Test.class")));
        }
    }
}


