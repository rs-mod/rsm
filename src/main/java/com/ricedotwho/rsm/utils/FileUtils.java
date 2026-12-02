package com.ricedotwho.rsm.utils;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.ricedotwho.rsm.core.RSM;
import com.ricedotwho.rsm.type.Color;
import com.ricedotwho.rsm.type.Rotation;
import com.ricedotwho.rsm.type.adapter.OptionalColorAdapter;
import lombok.Getter;
import lombok.experimental.UtilityClass;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.io.File;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

@UtilityClass
public class FileUtils {
    @Getter
    private final Gson gson = new GsonBuilder().setPrettyPrinting().registerTypeAdapter(Color.class, new OptionalColorAdapter(Color.WHITE.copy())).create();
    @Getter
    private final Gson pgson = new GsonBuilder().setPrettyPrinting().registerTypeAdapter(Color.class, new OptionalColorAdapter(Color.WHITE.copy())).create();
    @Getter
    private final File FILE_PATH = new File("config");

    public static final Type BLOCK_POS = new TypeToken<BlockPos>() {}.getType();
    public static final Type VEC3 = new TypeToken<Vec3>() {}.getType();
    public static final Type ROTATION = new TypeToken<Rotation>() {}.getType();
    public static final Type AABB = new TypeToken<AABB>() {}.getType();

    public File getSaveFileInCategory(String main, String category, String fileName){
        File mainPath = new File(FILE_PATH, main);
        //noinspection ResultOfMethodCallIgnored
        mainPath.mkdir();
        File rsPath = new File(mainPath, category);
        //noinspection ResultOfMethodCallIgnored
        rsPath.mkdir();
        return new File(rsPath, fileName);
    }

    public File getSaveFileInCategory(String category, String fileName){
        return getSaveFileInCategory("rsm", category, fileName);
    }

    public File getCategoryFolder(String main, String category){
        File mainPath = new File(FILE_PATH, main);
        //noinspection ResultOfMethodCallIgnored
        mainPath.mkdir();

        File rsPath = new File(mainPath, category);
        //noinspection ResultOfMethodCallIgnored
        rsPath.mkdir();

        return rsPath;
    }

    public File getCategoryFolder(String category){
        return getCategoryFolder("rsm", category);
    }

    public void writeJson(Object obj, File file) {
        writeJson(obj, file, true);
    }

    public void writeJson(Object obj, File file, boolean pretty) {
        try {
            Writer writer = new OutputStreamWriter(Files.newOutputStream(file.toPath()), StandardCharsets.UTF_8);

            if (pretty) {
                pgson.toJson(obj, writer);
            } else {
                gson.toJson(obj, writer);
            }

            writer.close();
        } catch (IOException e) {
            RSM.getLogger().error("Exception while writing to file {}", file.getName(), e);
        }
    }

    public void writeJson(Object obj, File file, Gson g) {
        try {
            Writer writer = new OutputStreamWriter(Files.newOutputStream(file.toPath()), StandardCharsets.UTF_8);

            g.toJson(obj, writer);

            writer.close();
        } catch (IOException e) {
            RSM.getLogger().error("Exception while writing to file {}", file.getName(), e);
        }
    }

    public String toJson(Object object, boolean pretty) {
        if(pretty) {
            return pgson.toJson(object);
        } else {
            return gson.toJson(object);
        }
    }

    public static boolean checkDir(File file, Object def) {
        try {
            if (file == null) {
                RSM.getLogger().info("file null");
                return true;
            }
            if (file.exists()) return true;
            File parentDir = file.getParentFile();
            if(parentDir != null && !parentDir.exists()) {
                if(!parentDir.mkdirs()) {
                    RSM.getLogger().error("Failed to create file: {}", parentDir.getName());
                    return false;
                }
            }
            try {
                if (file.createNewFile()) {
                    FileUtils.writeJson(def, file);
                    return false;
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            return true;
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }
}
