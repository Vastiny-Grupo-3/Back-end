package school.sptech.vastiny_projeto.e2e.uat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("UAT 5 - Validar baixa de estoque com justificativa e atualização do saldo")
class Uat05SaidaE2ETest extends UatE2ETestBase {

    /** Saída válida da planilha: saldo 14, baixa de 2 por Avaria, fica 12. */
    private Integer darBaixaPorAvaria() throws Exception {
        Integer bz001 = bz001ComSaldo(14);

        chamar(post("/produtos/" + bz001 + "/saidas"), "{\"quantidade\":2,\"justificativa\":\"Avaria\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidade").value(12));
        return bz001;
    }

    @Test
    @Order(1)
    @DisplayName("ID01 Registrar saída válida (saldo 14, baixa de 2 por Avaria: fica 12)")
    void id01() throws Exception {
        Integer bz001 = darBaixaPorAvaria();

        chamar(get("/produtos/" + bz001)).andExpect(jsonPath("$.quantidade").value(12));
    }

    @Test
    @Order(2)
    @DisplayName("ID02 Validar quantidade zero")
    void id02() throws Exception {
        Integer bz001 = bz001ComSaldo(12);

        chamar(post("/produtos/" + bz001 + "/saidas"), "{\"quantidade\":0,\"justificativa\":\"Ajuste UAT\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.quantidade").value("Informe uma quantidade maior que zero."));
        chamar(get("/produtos/" + bz001)).andExpect(jsonPath("$.quantidade").value(12));
    }

    @Test
    @Order(3)
    @DisplayName("ID03 Validar quantidade superior ao estoque (20 com saldo 12)")
    void id03() throws Exception {
        Integer bz001 = bz001ComSaldo(12);

        chamar(post("/produtos/" + bz001 + "/saidas"), "{\"quantidade\":20,\"justificativa\":\"Ajuste UAT\"}")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erros.quantidade").value("A quantidade não pode ser maior que o estoque disponível."));
        chamar(get("/produtos/" + bz001)).andExpect(jsonPath("$.quantidade").value(12));
    }

    @Test
    @Order(4)
    @DisplayName("ID04 Consultar histórico da movimentação")
    void id04() throws Exception {
        Integer bz001 = darBaixaPorAvaria();

        String filtro = "$[?(@.produtoId == %d && @.justificativa == 'Avaria')]".formatted(bz001);
        chamar(get("/movimentacoes").param("tipo", "SAIDA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath(filtro + ".nome", hasItem("Buzina Caracol 12V Grave/Aguda (par)")))
                .andExpect(jsonPath(filtro + ".quantidade", hasItem(2)))
                .andExpect(jsonPath(filtro + ".tipo", hasItem("SAIDA")))
                .andExpect(jsonPath(filtro + ".data", hasItem(LocalDate.now().toString())));
    }
}
