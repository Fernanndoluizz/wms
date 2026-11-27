package com.luiz.wms.service;

import com.luiz.wms.entity.Produto;
import com.luiz.wms.repository.ProdutoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProdutoServiceTest {

    @Mock
    private ProdutoRepository produtoRepository;

    @InjectMocks
    private ProdutoService produtoService;

    private Produto novoProduto() {
        return new Produto("SKU-001", "Caixa", "Caixa de cartão", 1.5, 10);
    }

    @Test
    void listarTodosDevolveOsProdutosDoRepositorio() {
        when(produtoRepository.findAll()).thenReturn(List.of(novoProduto()));

        List<Produto> resultado = produtoService.listarTodos();

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getSku()).isEqualTo("SKU-001");
    }

    @Test
    void cadastrarProdutoGuardaNoRepositorio() {
        Produto produto = novoProduto();
        when(produtoRepository.save(produto)).thenReturn(produto);

        Produto resultado = produtoService.cadastrarProduto(produto);

        assertThat(resultado).isSameAs(produto);
        verify(produtoRepository).save(produto);
    }

    @Test
    void buscarPorIdDevolveProdutoQuandoExiste() {
        Produto produto = novoProduto();
        when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));

        assertThat(produtoService.buscarPorId(1L)).isSameAs(produto);
    }

    @Test
    void buscarPorIdLancaNotFoundQuandoNaoExiste() {
        when(produtoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> produtoService.buscarPorId(99L))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
                        .isEqualTo(HttpStatus.NOT_FOUND));
    }

    @Test
    void atualizarProdutoCopiaTodosOsCampos() {
        Produto existente = novoProduto();
        Produto alteracoes = new Produto("SKU-002", "Palete", "Palete de madeira", 20.0, 3);
        when(produtoRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(produtoRepository.save(any(Produto.class))).thenAnswer(inv -> inv.getArgument(0));

        Produto resultado = produtoService.atualizarProduto(1L, alteracoes);

        assertThat(resultado.getSku()).isEqualTo("SKU-002");
        assertThat(resultado.getNome()).isEqualTo("Palete");
        assertThat(resultado.getDescricao()).isEqualTo("Palete de madeira");
        assertThat(resultado.getPeso()).isEqualTo(20.0);
        assertThat(resultado.getQuantidade()).isEqualTo(3);
    }

    @Test
    void atualizarProdutoInexistenteNaoGuardaNada() {
        when(produtoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> produtoService.atualizarProduto(99L, novoProduto()))
                .isInstanceOf(ResponseStatusException.class);
        verify(produtoRepository, never()).save(any());
    }
}
