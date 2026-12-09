package com.brassaria.intranet.dto;

import jakarta.validation.constraints.*;

public record CadastroRequest(
        @NotBlank(message = "Informe seu nome") @Size(max = 100) String nome,
        @NotBlank(message = "Informe um login")
        @Pattern(regexp = "[a-zA-Z0-9._-]{3,50}", message = "Login: 3 a 50 letras, números, ponto, hífen ou _") String login,
        @NotBlank(message = "Informe uma senha")
        @Size(min = 6, max = 72, message = "A senha deve ter de 6 a 72 caracteres") String senha) {}