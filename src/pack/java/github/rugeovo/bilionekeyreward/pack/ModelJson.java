package github.rugeovo.bilionekeyreward.pack;

import static github.rugeovo.bilionekeyreward.qr.GridSpec.*;
import java.util.StringJoiner;

final class ModelJson {
    // 57 modules × 0.375 × 2.5 = 53.4375 GUI pixels, inside three 18-pixel slots.
    private static final double STEP = 0.375;

    private static String face(int x, int y, int w, int h, int index) {
        double left = 8 + (x - WIDTH / 2.0) * STEP;
        double top = 8 - (y - WIDTH / 2.0) * STEP;
        String tint = index < 0 ? "" : ",\"tintindex\":" + index;
        return "{\"from\":[" + left + "," + (top-h*STEP) + ",8],\"to\":[" +
                (left+w*STEP) + "," + top + ",8],\"shade\":false,\"faces\":{\"south\":" +
                "{\"uv\":[0,0,16,16],\"texture\":\"#white\"" + tint + "}}}";
    }

    static String model() {
        StringJoiner faces = new StringJoiner(",");
        for (int i = 0; i < SIZE * SIZE; i++) {
            faces.add(face(MARGIN+i%SIZE, MARGIN+i/SIZE, 1, 1, i));
        }
        faces.add(face(0,0,WIDTH,MARGIN,-1));
        faces.add(face(0,WIDTH-MARGIN,WIDTH,MARGIN,-1));
        faces.add(face(0,MARGIN,MARGIN,SIZE,-1));
        faces.add(face(WIDTH-MARGIN,MARGIN,MARGIN,SIZE,-1));
        return "{\"gui_light\":\"front\",\"ambientocclusion\":false," +
                "\"textures\":{\"white\":\"bokr:item/white\",\"particle\":\"#white\"}," +
                "\"display\":{\"gui\":{\"scale\":[2.5,2.5,1]}},\"elements\":[" + faces + "]}";
    }

    static String item() {
        StringJoiner tints = new StringJoiner(",");
        for (int i = 0; i < SIZE * SIZE; i++) {
            tints.add("{\"type\":\"minecraft:custom_model_data\",\"index\":" + i + ",\"default\":16777215}");
        }
        return "{\"oversized_in_gui\":true,\"model\":{\"type\":\"minecraft:model\"," +
                "\"model\":\"bokr:item/" + MODEL + "\",\"tints\":[" + tints + "]}}";
    }
}

