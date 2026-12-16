package github.rugeovo.bilionekeyreward;

import org.junit.jupiter.api.Test;
import org.yaml.snakeyaml.Yaml;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.zip.ZipFile;

import static org.junit.jupiter.api.Assertions.*;
import static github.rugeovo.bilionekeyreward.qr.GridSpec.MODEL;

class CraftEnginePackTest {
    private static final Set<String> TEXTURE_ICONS = Set.of(
            "coin", "dislike", "favorite", "follow", "like", "qr_refresh"
    );
    private static final Set<String> STATIC_RESOURCES = Set.of(
            "bokr/pack.yml",
            "bokr/configuration/images.yml",
            "bokr/configuration/items.yml",
            "bokr/resourcepack/assets/bokr/textures/font/login.png",
            "bokr/resourcepack/assets/bokr/textures/item/coin.png",
            "bokr/resourcepack/assets/bokr/textures/item/dislike.png",
            "bokr/resourcepack/assets/bokr/textures/item/favorite.png",
            "bokr/resourcepack/assets/bokr/textures/item/follow.png",
            "bokr/resourcepack/assets/bokr/textures/item/like.png",
            "bokr/resourcepack/assets/bokr/textures/item/qr_refresh.png"
    );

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
            var expectedPaths = assets.stream()
                    .map(e -> "bokr/resourcepack/" + e.getName())
                    .collect(Collectors.toSet());
            expectedPaths.addAll(STATIC_RESOURCES);
            var actualPaths = zip.stream()
                    .filter(e -> !e.isDirectory())
                    .map(e -> e.getName())
                    .collect(Collectors.toSet());
            assertEquals(expectedPaths, actualPaths);

            for (var asset : assets) {
                String path = "bokr/resourcepack/" + asset.getName();
                var entry = zip.getEntry(path);
                assertNotNull(entry, path);
                var expected = client.getInputStream(asset).readAllBytes();
                assertArrayEquals(expected, zip.getInputStream(entry).readAllBytes(), path);
                assertArrayEquals(expected, Files.readAllBytes(root.resolve(path)), path);
            }
            for (var path : STATIC_RESOURCES) {
                var entry = zip.getEntry(path);
                assertNotNull(entry, path);
                assertArrayEquals(Files.readAllBytes(root.resolve(path)), zip.getInputStream(entry).readAllBytes(), path);
            }
        }
    }

    @Test void externalItemsUsePackModelsAndTextures() throws IOException {
        try (var zip = new ZipFile(root.resolve("BiliOneKeyReward-CraftEngine.zip").toFile())) {
            var entry = zip.getEntry("bokr/configuration/items.yml");
            assertNotNull(entry);
            assertArrayEquals(Files.readAllBytes(root.resolve(entry.getName())), zip.getInputStream(entry).readAllBytes());
            Map<String, Map<String, Map<String, Object>>> config = new Yaml().load(zip.getInputStream(entry));
            var items = config.get("items");

            var expectedIds = TEXTURE_ICONS.stream().map(id -> "bokr:" + id).collect(Collectors.toSet());
            expectedIds.add("bokr:qrcode");
            expectedIds.add("bokr:transparent");
            assertEquals(expectedIds, items.keySet());

            for (var id : Set.of("bokr:qrcode", "bokr:transparent")) {
                var item = items.get(id);
                assertEquals("minecraft:paper", item.get("material"));
                String model = id.equals("bokr:qrcode") ? MODEL : "transparent";
                assertEquals(Map.of("item_model", "bokr:" + model), item.get("data"));
                assertNull(item.get("model"));
                assertNotNull(zip.getEntry("bokr/resourcepack/assets/bokr/items/" + model + ".json"));
            }

            for (var name : TEXTURE_ICONS) {
                var item = items.get("bokr:" + name);
                assertEquals("minecraft:paper", item.get("material"));
                assertEquals("bokr:item/" + name, item.get("texture"));
                assertNull(item.get("model"));
                assertNotNull(zip.getEntry("bokr/resourcepack/assets/bokr/textures/item/" + name + ".png"));
            }
        }
    }

    @Test void guiImageMatchesPackTexture() throws IOException {
        try (var zip = new ZipFile(root.resolve("BiliOneKeyReward-CraftEngine.zip").toFile())) {
            var entry = zip.getEntry("bokr/configuration/images.yml");
            assertNotNull(entry);
            assertArrayEquals(Files.readAllBytes(root.resolve(entry.getName())), zip.getInputStream(entry).readAllBytes());
            Map<String, Map<String, Map<String, Object>>> config = new Yaml().load(zip.getInputStream(entry));
            var images = config.get("images");
            assertEquals(Set.of("bokr:login"), images.keySet());
            var login = images.get("bokr:login");
            assertEquals("bokr:font/login.png", login.get("file"));
            assertEquals("bokr:default", login.get("font"));
            assertEquals(204, login.get("height"));
            assertEquals(13, login.get("ascent"));
            assertNotNull(zip.getEntry("bokr/resourcepack/assets/bokr/textures/font/login.png"));
        }
    }
}
