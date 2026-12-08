package com.github.eyrekr.annotation;

public @interface Example {
    String data();
    String result() default "";
}
