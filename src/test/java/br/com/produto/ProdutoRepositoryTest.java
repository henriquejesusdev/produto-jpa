package br.com.produto;

import br.com.produto.entity.Produto;
import br.com.produto.repository.ProdutoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ProdutoRepositoryTest {

    @Autowired
    private ProdutoRepository produtoRepository;

    @Test
    void deveSalvarProduto() {
        Produto produto = novoProduto("Teclado", "199.90", 10);

        Produto produtoSalvo = produtoRepository.saveAndFlush(produto);

        assertThat(produtoSalvo.getId()).isNotNull();
        assertThat(produtoSalvo.getNome()).isEqualTo("Teclado");
        assertThat(produtoSalvo.getPreco()).isEqualByComparingTo("199.90");
        assertThat(produtoSalvo.getQuantidade()).isEqualTo(10);
    }

    @Test
    void deveBuscarProdutoPorId() {
        Produto produtoSalvo = produtoRepository.saveAndFlush(
                novoProduto("Mouse", "89.90", 20)
        );

        Optional<Produto> produtoEncontrado = produtoRepository.findById(produtoSalvo.getId());

        assertThat(produtoEncontrado).isPresent();
        assertThat(produtoEncontrado.get().getNome()).isEqualTo("Mouse");
    }

    @Test
    void deveListarProdutos() {
        produtoRepository.save(novoProduto("Monitor", "1299.90", 5));
        produtoRepository.save(novoProduto("Headset", "249.90", 8));
        produtoRepository.flush();

        List<Produto> produtos = produtoRepository.findAll();

        assertThat(produtos).hasSize(2);
        assertThat(produtos)
                .extracting(Produto::getNome)
                .containsExactlyInAnyOrder("Monitor", "Headset");
    }

    @Test
    void deveAtualizarProduto() {
        Produto produtoSalvo = produtoRepository.saveAndFlush(
                novoProduto("Notebook", "3500.00", 3)
        );

        produtoSalvo.setNome("Notebook Pro");
        produtoSalvo.setPreco(new BigDecimal("4200.00"));
        produtoSalvo.setQuantidade(4);
        Produto produtoAtualizado = produtoRepository.saveAndFlush(produtoSalvo);

        assertThat(produtoAtualizado.getNome()).isEqualTo("Notebook Pro");
        assertThat(produtoAtualizado.getPreco()).isEqualByComparingTo("4200.00");
        assertThat(produtoAtualizado.getQuantidade()).isEqualTo(4);
    }

    @Test
    void deveExcluirProduto() {
        Produto produtoSalvo = produtoRepository.saveAndFlush(
                novoProduto("Webcam", "299.90", 7)
        );

        produtoRepository.deleteById(produtoSalvo.getId());
        produtoRepository.flush();

        assertThat(produtoRepository.findById(produtoSalvo.getId())).isEmpty();
    }

    private Produto novoProduto(String nome, String preco, Integer quantidade) {
        return new Produto(null, nome, new BigDecimal(preco), quantidade);
    }
}
