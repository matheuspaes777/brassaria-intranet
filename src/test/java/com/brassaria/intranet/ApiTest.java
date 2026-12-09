package com.brassaria.intranet;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "app.upload-dir=target/test-uploads")
@AutoConfigureMockMvc
class ApiTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    private String token() throws Exception {
        String body = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\":\"admin\",\"senha\":\"admin123\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return json.readTree(body).get("token").asText();
    }

    @Test
    void loginInvalidoRetorna401() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\":\"admin\",\"senha\":\"errada\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void escritaSemTokenRetorna401() throws Exception {
        mvc.perform(post("/api/bebidas").contentType(MediaType.APPLICATION_JSON).content("{\"nome\":\"X\"}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(delete("/api/eventos/1")).andExpect(status().isUnauthorized());
    }

    @Test
    void ultimosRetornaTresOrdenadosPorData() throws Exception {
        mvc.perform(get("/api/eventos/ultimos"))
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].dataEvento").value("2026-12-18"));
    }

    @Test
    void institucionalRetornaMissaoVisaoValores() throws Exception {
        mvc.perform(get("/api/institucional"))
                .andExpect(jsonPath("$[*].chave", contains("destaque", "missao", "visao", "valores")));
    }

    @Test
    void eventoRecemCadastradoEntraNosUltimosMesmoComDataAntiga() throws Exception {
        String auth = "Bearer " + token();
        String criado = mvc.perform(post("/api/eventos").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"Novo\",\"dataEvento\":\"2020-01-01\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        mvc.perform(get("/api/eventos/ultimos")).andExpect(jsonPath("$[0].titulo").value("Novo"));
        // apaga para não afetar os outros testes (o banco é compartilhado)
        mvc.perform(delete("/api/eventos/" + json.readTree(criado).get("id").asLong()).header("Authorization", auth))
                .andExpect(status().isNoContent());
    }

    @Test
    void pesquisaFiltraPorNomeETitulo() throws Exception {
        mvc.perform(get("/api/pesquisa").param("q", "ipa"))
                .andExpect(jsonPath("$.bebidas[*].nome", contains("IPA Tropical")))
                .andExpect(jsonPath("$.eventos", hasSize(0)));
    }

    @Test
    void crudBebidaComUpload() throws Exception {
        String auth = "Bearer " + token();
        String criado = mvc.perform(post("/api/bebidas").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Teste Lager\",\"tipo\":\"Lager\",\"teorAlcoolico\":4.5}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long id = json.readTree(criado).get("id").asLong();

        mvc.perform(put("/api/bebidas/" + id).header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nome\":\"Lager Editada\"}"))
                .andExpect(jsonPath("$.nome").value("Lager Editada"));

        mvc.perform(multipart("/api/bebidas/" + id + "/imagem").file(
                        new MockMultipartFile("imagem", "a.png", "image/png", new byte[]{1, 2, 3}))
                        .header("Authorization", auth))
                .andExpect(jsonPath("$.imagemUrl", startsWith("/uploads/")));

        mvc.perform(multipart("/api/bebidas/" + id + "/imagem").file(
                        new MockMultipartFile("imagem", "x.html", "text/html", "<script>".getBytes()))
                        .header("Authorization", auth))
                .andExpect(status().isBadRequest());

        mvc.perform(delete("/api/bebidas/" + id).header("Authorization", auth)).andExpect(status().isNoContent());
        mvc.perform(get("/api/bebidas/" + id)).andExpect(status().isNotFound());
    }
}
