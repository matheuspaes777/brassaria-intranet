package com.brassaria.intranet.config;

import java.lang.annotation.*;

/** Controller acessível a qualquer usuário logado (cliente ou admin). */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface AreaLogada {}