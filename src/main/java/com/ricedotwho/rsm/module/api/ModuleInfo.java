package com.ricedotwho.rsm.module.api;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
public @interface ModuleInfo {
    String[] aliases() default {};
    String id();
    Category category() default Category.OTHER;
    int defaultKey() default -1;
    boolean keyIsAllowGui() default false;
    boolean keyIsMouse() default false;
    boolean alwaysDisabled() default false;
    boolean hasKeybind() default false;
    boolean isEnabled() default false;
    boolean isOverwrite() default false;
    String description() default "";
}
