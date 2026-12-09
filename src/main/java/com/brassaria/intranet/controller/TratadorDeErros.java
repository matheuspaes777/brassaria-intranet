package com.brassaria.intranet.controller;

import com.brassaria.intranet.dto.ErroResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.server.ResponseStatusException;

import java.util.stream.Collectors;

/** Um único formato de erro para toda a API: { status, mensagem }. */
@RestControllerAdvice
public class TratadorDeErros {

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErroResponse> negocio(ResponseStatusException e) {
        return erro(e.getStatusCode().value(), e.getReason());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponse> validacao(MethodArgumentNotValidException e) {
        String mensagem = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getDefaultMessage())
                .collect(Collectors.joining(". "));
        return erro(HttpStatus.BAD_REQUEST.value(), mensagem);
    }

    // ex.: dois cadastros simultâneos com o mesmo login (restrição unique do banco)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErroResponse> conflito(DataIntegrityViolationException e) {
        return erro(HttpStatus.CONFLICT.value(), "Registro duplicado ou em conflito");
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErroResponse> arquivoGrande(MaxUploadSizeExceededException e) {
        return erro(HttpStatus.PAYLOAD_TOO_LARGE.value(), "Imagem maior que 5 MB");
    }

    private ResponseEntity<ErroResponse> erro(int status, String mensagem) {
        return ResponseEntity.status(status).body(new ErroResponse(status, mensagem));
    }
}