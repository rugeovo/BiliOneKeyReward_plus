package github.rugeovo.bilionekeyreward;

import org.junit.jupiter.api.Test;
import org.yaml.snakeyaml.Yaml;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipFile;

import static org.junit.jupiter.api.Assertions.*;
import static github.rugeovo.bilionekeyreward.qr.GridSpec.MODEL;

class CraftEnginePackTest {
    private final Path root = Path.of(System.getProperty("craftEngineDir"));

    @Test void installArchiveMatchesDirectoryAndVanillaAssets() throws IOException {
        var vanilla = Path.of(System.getProperty("packDir"), "BiliOneKeyReward-1.21.11.zip");
        try (var zip = new ZipFile(root.resolve("BiliOneKeyReward-CraftEngine.zip").toFile());
             var client = new ZipFile(vanilla.toFile())) {
            var manifest = zip.getEntry("bokr/pack.yml");
            assertNotNull(manifest);
            var bytes = zip.getInputStream(manifest).readAllBytes();
            assertArrayEquals(Files.readAllBytes(root.resolve(manifest.getName())), bytes);
            Map<String, Object> metadata = new Yaml().load(zip.getInputStream(manifest));
            assertEquals("bokr", metadata.get("namespace"));
            assertEquals(true, metadata.get("enable"));
            assertEquals(System.getProperty("pluginVersion"), metadata.get("version"));

            var assets = client.stream().filter(e -> e.getName().startsWith("assets/bokr/")).toList();
            assertFalse(assets.isEmpty());
            assertEquals(assets.size() + 2, zip.stream().filter(e -> !e.isDirectory()).count());
            for (var asset : assets) {
                String path = "bokr/resourcepack/" + asset.getName();
                var entry = zip.getEntry(path);
                assertNotNull(entry, path);
                var expected = client.getInputStream(asset).readAllBytes();
                assertArrayEquals(expected, zip.getInputStream(entry).readAllBytes(), path);
                assertArrayEquals(expected, Files.readAllBytes(root.resolve(path)), path);
            }
        }
    }

    @Test void externalItemsUsePackModelsWithoutRegeneratingThem() throws IOException {
        try (var zip = new ZipFile(root.resolve("BiliOneKeyReward-CraftEngine.zip").toFile())) {
            var entry = zip.getEntry("bokr/configuration/items.yml");
            assertNotNull(entry);
            assertArrayEquals(Files.readAllBytes(root.resolve(entry.getName())), zip.getInputStream(entry).readAllBytes());
            Map<String, Map<String, Map<String, Object>>> config = new Yaml().load(zip.getInputStream(entry));
            var items = config.get("items");
            assertEquals(Set.of("bokr:qrcode", "bokr:transparent"), items.keySet());
            for (var id : items.keySet()) {
                var item = items.get(id);
                assertEquals("minecraft:paper", item.get("material"));
                String model = id.equals("bokr:qrcode") ? MODEL : "transparent";
                assertEquals(Map.of("item_model", "bokr:" + model), item.get("data"));
                assertNull(item.get("model"));
                assertNotNull(zip.getEntry("bokr/resourcepack/assets/bokr/items/" + model + ".json"));
            }
        }
    }
}
