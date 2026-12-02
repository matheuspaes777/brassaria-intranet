package com.brassaria.intranet.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.util.Map;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final Map<String, String> EXTENSOES = Map.of(
            "image/jpeg", "jpg", "image/png", "png", "image/gif", "gif", "image/webp", "webp");

    private final Path dir;

    public FileStorageService(@Value("${app.upload-dir}") String uploadDir) throws IOException {
        this.dir = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(dir);
    }

    /** Salva a imagem com nome aleatório e retorna a URL pública (/uploads/...). */
    public String salvar(MultipartFile arquivo) {
        if (arquivo == null || arquivo.isEmpty())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Arquivo vazio");
        // extensão vem da whitelist, nunca do nome enviado (evita .html/.js e path traversal)
        String ext = EXTENSOES.get(arquivo.getContentType());
        if (ext == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Formato inválido (use JPG, PNG, GIF ou WEBP)");

        String nome = UUID.randomUUID() + "." + ext;
        try (InputStream in = arquivo.getInputStream()) {
            Files.copy(in, dir.resolve(nome));
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Falha ao salvar imagem", e);
        }
        return "/uploads/" + nome;
    }

    /** Remove a imagem antiga; falha aqui não deve impedir a operação principal. */
    public void remover(String url) {
        if (url == null || !url.startsWith("/uploads/")) return;
        Path arquivo = dir.resolve(url.substring("/uploads/".length())).normalize();
        if (!arquivo.startsWith(dir)) return;
        try {
            Files.deleteIfExists(arquivo);
        } catch (IOException ignored) {
        }
    }
}
