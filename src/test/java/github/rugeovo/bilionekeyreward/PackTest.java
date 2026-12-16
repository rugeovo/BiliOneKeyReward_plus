package github.rugeovo.bilionekeyreward;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;
import java.io.*;
import java.nio.file.Path;
import java.util.zip.ZipFile;
import static github.rugeovo.bilionekeyreward.qr.GridSpec.*;
import static org.junit.jupiter.api.Assertions.*;

class PackTest {
    private JsonObject read(ZipFile zip, String path) throws IOException {
        try (var stream = zip.getInputStream(zip.getEntry(path))) {
            return JsonParser.parseReader(new InputStreamReader(stream)).getAsJsonObject();
        }
    }

    @Test void transparentButtonUsesEmptyModel() throws IOException {
        var path = Path.of(System.getProperty("packDir"), "BiliOneKeyReward-1.21.11.zip");
        try (var zip = new ZipFile(path.toFile())) {
            var item = read(zip, "assets/bokr/items/transparent.json");
            assertEquals("minecraft:empty", item.getAsJsonObject("model").get("type").getAsString());
        }
    }

    @Test void compactModelFitsAndDecodesAtGuiScales() throws Exception {
        var path = Path.of(System.getProperty("packDir"), "BiliOneKeyReward-1.21.11.zip");
        try (var zip = new ZipFile(path.toFile())) {
            var model = read(zip, "assets/bokr/models/item/" + MODEL + ".json");
            var scale = model.getAsJsonObject("display").getAsJsonObject("gui").getAsJsonArray("scale");
            var faces = model.getAsJsonArray("elements");
            String text = "https://example.invalid/login?key=0123456789abcdef0123456789abcdef";
            boolean[] bits = github.rugeovo.bilionekeyreward.qr.QrEncoder.encode(text);
            for (int gui = 2; gui <= 4; gui++) {
                int side = 54 * gui;
                int[] pixels = new int[side * side];
                java.util.Arrays.fill(pixels, 0x888888);
                for (var element : faces) {
                    var rect = element.getAsJsonObject();
                    var from = rect.getAsJsonArray("from");
                    var to = rect.getAsJsonArray("to");
                    var face = rect.getAsJsonObject("faces").getAsJsonObject("south");
                    int color = face.has("tintindex") && bits[face.get("tintindex").getAsInt()] ? 0 : 0xffffff;
                    double sx = scale.get(0).getAsDouble() * gui;
                    double sy = scale.get(1).getAsDouble() * gui;
                    int left = edge(side, (from.get(0).getAsDouble() - 8) * sx);
                    int right = edge(side, (to.get(0).getAsDouble() - 8) * sx);
                    int top = edge(side, (8 - to.get(1).getAsDouble()) * sy);
                    int bottom = edge(side, (8 - from.get(1).getAsDouble()) * sy);
                    for (int y = top; y < bottom; y++)
                        java.util.Arrays.fill(pixels, y * side + left, y * side + right, color);
                }
                var source = new com.google.zxing.RGBLuminanceSource(side, side, pixels);
                var bitmap = new com.google.zxing.BinaryBitmap(new com.google.zxing.common.HybridBinarizer(source));
                assertEquals(text, new com.google.zxing.qrcode.QRCodeReader().decode(bitmap).getText());
            }
        }
    }

    private static int edge(int side, double offset) {
        assertTrue(Math.abs(offset) <= side / 2.0, "Model extends beyond three slots");
        return (int) Math.round(side / 2.0 + offset);
    }
    @Test void modelMatchesColorList() throws IOException {
        var path = Path.of(System.getProperty("packDir"),"BiliOneKeyReward-1.21.11.zip");
        try (var zip = new ZipFile(path.toFile())) {
            assertNotNull(zip.getEntry("pack.mcmeta"));
            assertNotNull(zip.getEntry("assets/bokr/textures/item/white.png"));
            var item = read(zip,"assets/bokr/items/"+MODEL+".json").getAsJsonObject("model");
            assertEquals("bokr:item/"+MODEL,item.get("model").getAsString());
            var tints = item.getAsJsonArray("tints");
            var faces = read(zip,"assets/bokr/models/item/"+MODEL+".json").getAsJsonArray("elements");
            assertEquals(SIZE*SIZE,tints.size());
            assertEquals(tints.size()+4,faces.size());
            for (int i = 0; i < faces.size(); i++) {
                var element = faces.get(i).getAsJsonObject();
                var face = element.getAsJsonObject("faces").getAsJsonObject("south");
                if (i >= tints.size()) {
                    assertFalse(face.has("tintindex"));
                    continue;
                }
                assertEquals(i,face.get("tintindex").getAsInt());
                assertEquals(i,tints.get(i).getAsJsonObject().get("index").getAsInt());
                assertEquals(8+(i%SIZE-SIZE/2.0)*0.375,element.getAsJsonArray("from").get(0).getAsDouble());
                assertEquals(8-(i/SIZE-SIZE/2.0)*0.375,element.getAsJsonArray("to").get(1).getAsDouble());
            }
        }
    }

}


