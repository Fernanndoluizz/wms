package com.luiz.wms.controller;

import com.luiz.wms.entity.Produto;
import com.luiz.wms.service.ProdutoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProdutoController.class)
class ProdutoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProdutoService produtoService;

    @Test
    void getProdutosDevolve200ComALista() throws Exception {
        when(produtoService.listarTodos())
                .thenReturn(List.of(new Produto("SKU-001", "Caixa", null, 1.5, 10)));

        mockMvc.perform(get("/produtos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].sku").value("SKU-001"));
    }

    @Test
    void getProdutoInexistenteDevolve404() throws Exception {
        when(produtoService.buscarPorId(99L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND));

        mockMvc.perform(get("/produtos/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void postProdutoValidoDevolve200() throws Exception {
        when(produtoService.cadastrarProduto(any(Produto.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        mockMvc.perform(post("/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sku\":\"SKU-001\",\"nome\":\"Caixa\",\"peso\":1.5,\"quantidade\":10}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Caixa"));
    }

    @Test
    void postProdutoSemNomeDevolve400() throws Exception {
        mockMvc.perform(post("/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sku\":\"SKU-001\",\"nome\":\"\",\"peso\":1.5,\"quantidade\":10}"))
                .andExpect(status().isBadRequest());

        verify(produtoService, never()).cadastrarProduto(any());
    }

    @Test
    void postProdutoComQuantidadeNegativaDevolve400() throws Exception {
        mockMvc.perform(post("/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sku\":\"SKU-001\",\"nome\":\"Caixa\",\"peso\":1.5,\"quantidade\":-1}"))
                .andExpect(status().isBadRequest());
    }
}
