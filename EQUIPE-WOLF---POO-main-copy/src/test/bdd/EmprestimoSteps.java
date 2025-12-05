package br.com.shelfwise.bdd;

import br.com.shelfwise.domain.Emprestimo;
import br.com.shelfwise.domain.Livro;
import br.com.shelfwise.domain.Membro;
import br.com.shelfwise.exception.ValidacaoException;
import br.com.shelfwise.repository.EmprestimoRepository;
import br.com.shelfwise.repository.LivroRepository;
import br.com.shelfwise.repository.MembroRepository;
import br.com.shelfwise.service.BibliotecaService;
import io.cucumber.java.pt.*; 
import org.junit.jupiter.api.Assertions;
import org.mockito.Mockito;
import java.util.Optional;

public class EmprestimoSteps {


    private LivroRepository livroRepo = Mockito.mock(LivroRepository.class);
    private MembroRepository membroRepo = Mockito.mock(MembroRepository.class);
    private EmprestimoRepository emprestimoRepo = Mockito.mock(EmprestimoRepository.class);
    private BibliotecaService service = new BibliotecaService(livroRepo, membroRepo, emprestimoRepo);

    private Exception erroCapturado;
    private Livro livroAtual;
    private Membro membroAtual;

    @Dado("que o livro com ISBN {string} está cadastrado e disponível")
    public void livroCadastradoDisponivel(String isbn) {
        livroAtual = new Livro("Livro Teste", "Autor Teste", isbn);
        livroAtual.setDisponivel(true);
        Mockito.when(livroRepo.buscarPorIsbn(isbn)).thenReturn(Optional.of(livroAtual));
    }

    @Dado("que o membro com ID {int} está cadastrado e sem pendências")
    public void membroCadastrado(int id) {
        membroAtual = new Membro(id, "Membro Teste", "teste@cesar.school", "123");
        Mockito.when(membroRepo.buscarPorId(id)).thenReturn(Optional.of(membroAtual));
    }
    
    @Dado("que o livro com ISBN {string} já está emprestado")
    public void livroIndisponivel(String isbn) {
        livroAtual = new Livro("Livro Ocupado", "Autor X", isbn);
        livroAtual.setDisponivel(false); 
        Mockito.when(livroRepo.buscarPorIsbn(isbn)).thenReturn(Optional.of(livroAtual));
    }

    @Quando("solicito o registro do empréstimo do livro {string} para o membro {int}")
    public void solicitarEmprestimo(String isbn, int idMembro) {
        try {
            service.registrarEmprestimo(isbn, idMembro);
        } catch (ValidacaoException e) {
            erroCapturado = e;
        }
    }

    @Então("o empréstimo deve ser realizado com sucesso")
    public void verificarSucesso() {
        Assertions.assertNull(erroCapturado, "Não deveria ter ocorrido erro");
        Mockito.verify(emprestimoRepo, Mockito.times(1)).adicionar(Mockito.any(Emprestimo.class));
    }

    @Então("o status do livro {string} deve mudar para indisponível")
    public void verificarIndisponibilidade(String isbn) {
        Assertions.assertFalse(livroAtual.isDisponivel());
    }
    
    @Então("o sistema deve impedir o empréstimo")
    public void verificarErro() {
        Assertions.assertNotNull(erroCapturado);
    }
    
    @Então("devo ver uma mensagem de erro informando que o livro não está disponível")
    public void verificarMensagemErro() {
        Assertions.assertTrue(erroCapturado.getMessage().contains("não está disponível"));
    }
}