package github.rugeovo.bilionekeyreward.pack;

import static github.rugeovo.bilionekeyreward.qr.GridSpec.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.zip.*;
import javax.imageio.ImageIO;
import static java.nio.charset.StandardCharsets.UTF_8;

public final class PackGenerator {
    private static final String ROOT = "assets/bokr/";

    private static void put(ZipOutputStream zip, String path, byte[] bytes) throws IOException {
        ZipEntry entry = new ZipEntry(path);
        entry.setTime(0);
        zip.putNextEntry(entry);
        zip.write(bytes);
        zip.closeEntry();
    }

    private static void generate(Path output) throws Exception {
        String model = ModelJson.model();
        String item = ModelJson.item();
        BufferedImage white = new BufferedImage(16,16,BufferedImage.TYPE_INT_RGB);
        for (int i = 0; i < 256; i++) white.setRGB(i%16,i/16,0xffffff);
        ByteArrayOutputStream png = new ByteArrayOutputStream();
        ImageIO.write(white,"png",png);
        try (ZipOutputStream zip = new ZipOutputStream(Files.newOutputStream(output))) {
            put(zip,"pack.mcmeta",("{\"pack\":{\"min_format\":[75,0],\"max_format\":[75,0]," +
                    "\"description\":\"BiliOneKeyReward | Paper 1.21.11\"}}").getBytes(UTF_8));
            put(zip,ROOT+"items/transparent.json","{\"model\":{\"type\":\"minecraft:empty\"}}".getBytes(UTF_8));
            put(zip,ROOT+"items/"+MODEL+".json",item.getBytes(UTF_8));
            put(zip,ROOT+"models/item/"+MODEL+".json",model.getBytes(UTF_8));
            put(zip,ROOT+"textures/item/white.png",png.toByteArray());
        }
    }

    public static void main(String[] args) throws Exception {
        Path dir = Files.createDirectories(Paths.get(args[0]));
        ReferenceImage.write(dir.resolve("reference.png"));
        Path zip = dir.resolve("BiliOneKeyReward-1.21.11.zip");
        generate(zip);
        byte[] hash = MessageDigest.getInstance("SHA-1").digest(Files.readAllBytes(zip));
        StringBuilder hex = new StringBuilder();
        for (byte b : hash) hex.append(String.format("%02x",b));
        Files.write(dir.resolve(zip.getFileName()+".sha1"), hex.toString().getBytes(UTF_8));
        System.out.println("Pack SHA-1 " + hex);
    }
}

