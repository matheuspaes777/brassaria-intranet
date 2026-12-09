package com.brassaria.intranet.dto;

import com.brassaria.intranet.model.Perfil;

public record LoginResponse(String token, String login, String nome, Perfil perfil) {}