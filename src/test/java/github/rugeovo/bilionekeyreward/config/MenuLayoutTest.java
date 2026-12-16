package github.rugeovo.bilionekeyreward.config;

import org.junit.jupiter.api.Test;
import org.yaml.snakeyaml.Yaml;
import java.util.List;
import java.util.Map;
import java.util.jar.JarFile;
import static org.junit.jupiter.api.Assertions.*;

class MenuLayoutTest {
    private static final String EMPTY = ".........";

    @Test void packagedMenuUsesOriginalSlots() throws Exception {
        try (var jar = new JarFile(System.getProperty("pluginJar"))) {
            Map<String, Object> config = new Yaml().load(jar.getInputStream(jar.getEntry("menus/login.yml")));
            assertEquals("&f<shift:-8><image:bokr:login>", config.get("title"));
            var rows = ((List<?>) config.get("layout")).stream().map(String.class::cast).toList();
            assertEquals(5, rows.size());
            assertEquals(22, new MenuLayout(rows).getQrSlot());
            assertEquals(40, String.join("", rows).indexOf('C'));
            var icons = (Map<?, ?>) config.get("icons");
            var q = (Map<?, ?>) icons.get("Q");
            var variants = (Map<?, ?>) q.get("icons");
            var ready = (Map<?, ?>) variants.get(20);
            var retry = (Map<?, ?>) variants.get(10);
            assertExternal(q, "transparent");
            assertExternal(ready, "qrcode");
            assertExternal(retry, "qr_refresh");
            assertExternal((Map<?, ?>) icons.get("C"), "transparent");
            assertEquals(true, ((Map<?, ?>) ready.get("display")).get("hideTooltip"));
            assertTrue(ready.get("condition").toString().contains("ready"));
            assertTrue(retry.get("condition").toString().contains("retry"));
            assertNull(jar.getEntry("menu.yml"));
        }
    }

    private void assertExternal(Map<?, ?> icon, String id) {
        var display = (Map<?, ?>) icon.get("display");
        assertEquals("craftengine:bokr:" + id, display.get("itembase"));
        assertFalse(display.containsKey("material"));
        assertFalse(display.containsKey("itemModel"));
    }

    @Test void compactLayoutFitsThreeRows() {
        assertEquals(10, new MenuLayout(List.of(EMPTY, ".Q.C.....", EMPTY)).getQrSlot());
        assertThrows(IllegalArgumentException.class, () -> new MenuLayout(List.of("..C......", ".Q.......", EMPTY)));
        assertThrows(IllegalArgumentException.class, () -> new MenuLayout(List.of(".Q.C.....", EMPTY, EMPTY)));
    }

    @Test void movedQrUsesConfiguredSlot() {
        var layout = new MenuLayout(List.of("........C", EMPTY, "..Q......", EMPTY, EMPTY));
        assertEquals(20, layout.getQrSlot());
    }

    @Test void rejectsClippedOverlappingOrAmbiguousLayouts() {
        for (String row : List.of("Q.......C", "....QC...", "....QQ..C", "....Q....",
                "........C", "....QX..C", "....Q..C")) {
            assertThrows(IllegalArgumentException.class,
                    () -> new MenuLayout(List.of(EMPTY, EMPTY, row, EMPTY, EMPTY)), row);
        }
    }
}




