package com.ricedotwho.rsm.module.impl.render;

import com.ricedotwho.rsm.module.api.Category;
import com.ricedotwho.rsm.module.api.Module;
import com.ricedotwho.rsm.module.api.ModuleInfo;
import lombok.Getter;

@ModuleInfo(aliases = "No Front Camera", id = "no-front-camera", category = Category.RENDER)
public class NoFrontCamera extends Module {
    @Getter
    public static final NoFrontCamera instance = new NoFrontCamera();
}
