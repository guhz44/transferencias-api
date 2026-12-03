package br.com.exemplo.transferencias;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class TransferenciaIT {

    @Autowired MockMvc mvc;

    private String criarConta(String titular, String saldo) throws Exception {
        String corpo = mvc.perform(post("/contas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titular\":\"" + titular + "\",\"saldoInicial\":" + saldo + "}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(corpo, "$.id");
    }

    private String transferencia(String origem, String destino, String valor) {
        return "{\"origemId\":\"" + origem + "\",\"destinoId\":\"" + destino + "\",\"valor\":" + valor + "}";
    }

    @Test
    void transfereEEhIdempotente() throws Exception {
        String a = criarConta("Ana", "100.00");
        String b = criarConta("Beto", "0.00");
        String corpo = transferencia(a, b, "40.00");

        mvc.perform(post("/transferencias").header("Idempotency-Key", "chave-1")
                        .contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isCreated());

        // mesma chave: não debita de novo e devolve 200
        mvc.perform(post("/transferencias").header("Idempotency-Key", "chave-1")
                        .contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isOk());

        mvc.perform(get("/contas/" + a)).andExpect(jsonPath("$.saldo").value(60.0));
        mvc.perform(get("/contas/" + b)).andExpect(jsonPath("$.saldo").value(40.0));
        mvc.perform(get("/contas/" + a + "/extrato"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].tipo").value("DEBITO"));
    }

    @Test
    void retorna422QuandoSaldoInsuficiente() throws Exception {
        String a = criarConta("Ana", "10.00");
        String b = criarConta("Beto", "0.00");

        mvc.perform(post("/transferencias").header("Idempotency-Key", "chave-2")
                        .contentType(MediaType.APPLICATION_JSON).content(transferencia(a, b, "50.00")))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void retorna400SemIdempotencyKey() throws Exception {
        String a = criarConta("Ana", "10.00");
        String b = criarConta("Beto", "0.00");

        mvc.perform(post("/transferencias")
                        .contentType(MediaType.APPLICATION_JSON).content(transferencia(a, b, "1.00")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void retorna400ParaValorInvalido() throws Exception {
        String a = criarConta("Ana", "10.00");
        String b = criarConta("Beto", "0.00");

        mvc.perform(post("/transferencias").header("Idempotency-Key", "chave-3")
                        .contentType(MediaType.APPLICATION_JSON).content(transferencia(a, b, "-5")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void retorna404ParaContaInexistente() throws Exception {
        mvc.perform(get("/contas/" + UUID.randomUUID())).andExpect(status().isNotFound());
    }
}
