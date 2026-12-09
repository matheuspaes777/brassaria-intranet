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
                        .content("{\"login\":\"admin\",\"senha\":\"senha-so-de-teste\"}"))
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
    void bebidasVemOrdenadasPorNome() throws Exception {
        mvc.perform(get("/api/bebidas")).andExpect(jsonPath("$[0].nome").value("Cidra de Maçã"));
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
    void clienteSeCadastraFavoritaEInscreveMasNaoAdministra() throws Exception {
        String cadastro = "{\"nome\":\"Ana\",\"login\":\"ana.teste\",\"senha\":\"segredo1\"}";
        String corpo = mvc.perform(post("/api/auth/cadastro").contentType(MediaType.APPLICATION_JSON).content(cadastro))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.perfil").value("CLIENTE"))
                .andReturn().getResponse().getContentAsString();
        mvc.perform(post("/api/auth/cadastro").contentType(MediaType.APPLICATION_JSON).content(cadastro))
                .andExpect(status().isConflict());
        String cliente = "Bearer " + json.readTree(corpo).get("token").asText();

        // cliente não administra
        mvc.perform(post("/api/bebidas").header("Authorization", cliente)
                .contentType(MediaType.APPLICATION_JSON).content("{\"nome\":\"X\"}")).andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/resumo").header("Authorization", cliente)).andExpect(status().isForbidden());
        mvc.perform(get("/api/minha-conta")).andExpect(status().isUnauthorized());

        // evento próprio do teste, para não alterar os dados de exemplo
        String admin = "Bearer " + token();
        String ev = mvc.perform(post("/api/eventos").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"titulo\":\"Teste N:N\",\"dataEvento\":\"2020-02-02\"}"))
                .andReturn().getResponse().getContentAsString();
        long evento = json.readTree(ev).get("id").asLong();

        for (int i = 0; i < 2; i++) { // repetir não pode duplicar
            mvc.perform(put("/api/minha-conta/eventos/" + evento).header("Authorization", cliente))
                    .andExpect(status().isNoContent());
            mvc.perform(put("/api/minha-conta/favoritas/1").header("Authorization", cliente))
                    .andExpect(status().isNoContent());
        }
        mvc.perform(get("/api/minha-conta").header("Authorization", cliente))
                .andExpect(jsonPath("$.favoritas", hasSize(1)))
                .andExpect(jsonPath("$.eventos", hasSize(1)));
        mvc.perform(get("/api/admin/resumo").header("Authorization", admin))
                .andExpect(jsonPath("$.inscricoes[?(@.evento=='Teste N:N')].total").value(1));

        // excluir um evento com inscritos não pode violar chave estrangeira
        mvc.perform(delete("/api/eventos/" + evento).header("Authorization", admin)).andExpect(status().isNoContent());
        mvc.perform(delete("/api/minha-conta/favoritas/1").header("Authorization", cliente)).andExpect(status().isNoContent());
        mvc.perform(get("/api/minha-conta").header("Authorization", cliente))
                .andExpect(jsonPath("$.favoritas", hasSize(0)))
                .andExpect(jsonPath("$.eventos", hasSize(0)));

        mvc.perform(post("/api/auth/logout").header("Authorization", cliente)).andExpect(status().isNoContent());
        mvc.perform(get("/api/minha-conta").header("Authorization", cliente)).andExpect(status().isUnauthorized());
    }

    @Test
    void clienteCompraEPrecoVemDoServidor() throws Exception {
        String corpo = mvc.perform(post("/api/auth/cadastro").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Caio\",\"login\":\"caio.compra\",\"senha\":\"segredo1\"}"))
                .andReturn().getResponse().getContentAsString();
        String cliente = "Bearer " + json.readTree(corpo).get("token").asText();
        String pedido = "{\"itens\":[{\"bebidaId\":1,\"quantidade\":2}],\"maiorDeIdade\":true}";

        mvc.perform(post("/api/minha-conta/pedidos").contentType(MediaType.APPLICATION_JSON).content(pedido))
                .andExpect(status().isUnauthorized());
        for (String invalido : new String[]{
                pedido.replace("true", "false"), pedido.replace("2}", "0}"), "{\"itens\":[],\"maiorDeIdade\":true}"}) {
            mvc.perform(post("/api/minha-conta/pedidos").header("Authorization", cliente)
                    .contentType(MediaType.APPLICATION_JSON).content(invalido)).andExpect(status().isBadRequest());
        }
        mvc.perform(post("/api/minha-conta/pedidos").header("Authorization", cliente)
                        .contentType(MediaType.APPLICATION_JSON).content(pedido))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.total").value(25.80));
        mvc.perform(get("/api/minha-conta/pedidos").header("Authorization", cliente))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].itens[0].bebida").value("Pilsen Clássica"));

        mvc.perform(get("/api/admin/pedidos").header("Authorization", cliente)).andExpect(status().isForbidden());
        String admin = "Bearer " + token();
        mvc.perform(get("/api/admin/pedidos").header("Authorization", admin))
                .andExpect(jsonPath("$[0].cliente").value("Caio"));
        mvc.perform(delete("/api/bebidas/1").header("Authorization", admin)).andExpect(status().isConflict());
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
