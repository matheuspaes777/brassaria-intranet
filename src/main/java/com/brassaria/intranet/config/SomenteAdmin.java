package com.brassaria.intranet.config;

import java.lang.annotation.*;

/** Controller em que até a leitura (GET) exige perfil ADMIN. */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface SomenteAdmin {}