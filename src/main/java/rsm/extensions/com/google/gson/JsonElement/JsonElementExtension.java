package rsm.extensions.com.google.gson.JsonElement;

import com.google.gson.JsonElement;
import com.ricedotwho.rsm.type.Rotation;
import com.ricedotwho.rsm.utils.FileUtils;
import manifold.ext.rt.api.Extension;
import manifold.ext.rt.api.This;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.EnumUtils;

@Extension
@SuppressWarnings("unused")
public class JsonElementExtension {
  public static AABB getAsAABB(@This JsonElement element) {
    return FileUtils.getGson().fromJson(element, FileUtils.AABB);
  }

  public static Vec3 getAsVec3(@This JsonElement element) {
    return FileUtils.getGson().fromJson(element, FileUtils.VEC3);
  }

  public static Rotation getAsRotation(@This JsonElement element) {
    return FileUtils.getGson().fromJson(element, FileUtils.ROTATION);
  }

  public static <T extends Enum<T>> T getAsEnum(@This JsonElement element, Class<T> clazz) throws IllegalArgumentException {
    return EnumUtils.getEnum(clazz, element.getAsString());
  }

  public static BlockPos getAsBlockPos(@This JsonElement element) throws IllegalArgumentException {
    return FileUtils.getGson().fromJson(element, FileUtils.BLOCK_POS);
  }

  public static Direction getAsDirection(@This JsonElement element) {
    return Direction.valueOf(element.getAsString());
  }
}
