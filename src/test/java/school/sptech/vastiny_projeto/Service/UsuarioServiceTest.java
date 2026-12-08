package school.sptech.vastiny_projeto.Service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import school.sptech.vastiny_projeto.DTO.Usuario.AtualizarContaRequestDto;
import school.sptech.vastiny_projeto.Exception.ConflitoException;
import school.sptech.vastiny_projeto.Exception.NaoEncontradoException;
import school.sptech.vastiny_projeto.Exception.ValidacaoException;
import school.sptech.vastiny_projeto.Repository.MovimentacaoEstoqueRepository;
import school.sptech.vastiny_projeto.Repository.UsuarioRepository;
import school.sptech.vastiny_projeto.Repository.VendaRepository;
import school.sptech.vastiny_projeto.entity.Usuario;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private VendaRepository vendaRepository;
    @Mock
    private MovimentacaoEstoqueRepository movimentacaoRepository;
    @InjectMocks
    private UsuarioService service;

    private Usuario usuario(Integer id, String email) {
        return new Usuario(id, "Nome " + id, email, "hash", null);
    }

    @Test
    @DisplayName("listar devolve todos os usuários")
    void listar() {
        when(usuarioRepository.findAll()).thenReturn(List.of(usuario(1, "a@a.com")));
        assertThat(service.listar()).hasSize(1);
    }

    @Test
    @DisplayName("buscarPorId devolve o usuário ou lança 404")
    void buscarPorId() {
        when(usuarioRepository.findById(1)).thenReturn(Optional.of(usuario(1, "a@a.com")));
        when(usuarioRepository.findById(2)).thenReturn(Optional.empty());

        assertThat(service.buscarPorId(1).getEmail()).isEqualTo("a@a.com");
        assertThatThrownBy(() -> service.buscarPorId(2)).isInstanceOf(NaoEncontradoException.class);
    }

    @Test
    @DisplayName("buscarPorEmail devolve o usuário ou lança 404")
    void buscarPorEmail() {
        when(usuarioRepository.findByEmail("a@a.com")).thenReturn(Optional.of(usuario(1, "a@a.com")));
        when(usuarioRepository.findByEmail("x@x.com")).thenReturn(Optional.empty());

        assertThat(service.buscarPorEmail("a@a.com").getId()).isEqualTo(1);
        assertThatThrownBy(() -> service.buscarPorEmail("x@x.com"))
                .isInstanceOf(NaoEncontradoException.class)
                .hasMessage("Usuário não encontrado!");
    }

    @Test
    @DisplayName("criar codifica a senha, preenche a data e salva")
    void criarOk() {
        Usuario novo = new Usuario(null, "Ana", "ana@a.com", "Senha123", null);
        when(usuarioRepository.findByEmail("ana@a.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("Senha123")).thenReturn("HASH");
        when(usuarioRepository.save(novo)).thenReturn(novo);

        Usuario salvo = service.criar(novo);

        assertThat(salvo.getSenha()).isEqualTo("HASH");
        assertThat(salvo.getDataCadastro()).isNotNull();
    }

    @Test
    @DisplayName("criar com e-mail já cadastrado lança conflito")
    void criarEmailRepetido() {
        when(usuarioRepository.findByEmail("ana@a.com")).thenReturn(Optional.of(usuario(1, "ana@a.com")));
        assertThatThrownBy(() -> service.criar(new Usuario(null, "Ana", "ana@a.com", "x", null)))
                .isInstanceOf(ConflitoException.class);
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    @DisplayName("atualizar sem nova senha muda só nome e e-mail (com trim)")
    void atualizarSemSenha() {
        Usuario u = usuario(1, "a@a.com");
        when(usuarioRepository.findById(1)).thenReturn(Optional.of(u));
        when(usuarioRepository.findByEmail("b@b.com")).thenReturn(Optional.empty());
        when(usuarioRepository.save(u)).thenReturn(u);

        Usuario r = service.atualizar(1, new AtualizarContaRequestDto(" Novo ", " b@b.com ", null, null));

        assertThat(r.getNome()).isEqualTo("Novo");
        assertThat(r.getEmail()).isEqualTo("b@b.com");
        assertThat(r.getSenha()).isEqualTo("hash");
    }

    @Test
    @DisplayName("atualizar mantendo o próprio e-mail não é conflito")
    void atualizarMesmoEmail() {
        Usuario u = usuario(1, "a@a.com");
        when(usuarioRepository.findById(1)).thenReturn(Optional.of(u));
        when(usuarioRepository.findByEmail("a@a.com")).thenReturn(Optional.of(u));
        when(usuarioRepository.save(u)).thenReturn(u);

        assertThat(service.atualizar(1, new AtualizarContaRequestDto("N", "a@a.com", null, "")).getEmail())
                .isEqualTo("a@a.com");
    }

    @Test
    @DisplayName("atualizar para e-mail de outra conta lança conflito")
    void atualizarEmailDeOutro() {
        when(usuarioRepository.findById(1)).thenReturn(Optional.of(usuario(1, "a@a.com")));
        when(usuarioRepository.findByEmail("b@b.com")).thenReturn(Optional.of(usuario(2, "b@b.com")));

        assertThatThrownBy(() -> service.atualizar(1, new AtualizarContaRequestDto("N", "b@b.com", null, null)))
                .isInstanceOf(ConflitoException.class)
                .hasMessage("Este e-mail já está em uso.");
    }

    @Test
    @DisplayName("atualizar com nova senha e senha atual correta troca a senha")
    void atualizarTrocaSenha() {
        Usuario u = usuario(1, "a@a.com");
        when(usuarioRepository.findById(1)).thenReturn(Optional.of(u));
        when(usuarioRepository.findByEmail("a@a.com")).thenReturn(Optional.empty());
        when(passwordEncoder.matches("Atual123", "hash")).thenReturn(true);
        when(passwordEncoder.encode("Nova1234")).thenReturn("NOVOHASH");
        when(usuarioRepository.save(u)).thenReturn(u);

        Usuario r = service.atualizar(1, new AtualizarContaRequestDto("N", "a@a.com", "Atual123", "Nova1234"));

        assertThat(r.getSenha()).isEqualTo("NOVOHASH");
    }

    @Test
    @DisplayName("atualizar com nova senha e senha atual errada lança validação")
    void atualizarSenhaAtualErrada() {
        when(usuarioRepository.findById(1)).thenReturn(Optional.of(usuario(1, "a@a.com")));
        when(usuarioRepository.findByEmail("a@a.com")).thenReturn(Optional.empty());
        when(passwordEncoder.matches("errada", "hash")).thenReturn(false);

        assertThatThrownBy(() -> service.atualizar(1, new AtualizarContaRequestDto("N", "a@a.com", "errada", "Nova1234")))
                .isInstanceOf(ValidacaoException.class)
                .hasMessage("A senha atual não confere.");
    }

    @Test
    @DisplayName("atualizar com nova senha e sem senha atual lança validação")
    void atualizarSemSenhaAtual() {
        when(usuarioRepository.findById(1)).thenReturn(Optional.of(usuario(1, "a@a.com")));
        when(usuarioRepository.findByEmail("a@a.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.atualizar(1, new AtualizarContaRequestDto("N", "a@a.com", null, "Nova1234")))
                .isInstanceOf(ValidacaoException.class);
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    @DisplayName("excluir com a senha certa desvincula vendas e movimentações e apaga a conta")
    void excluirOk() {
        Usuario u = usuario(1, "a@a.com");
        when(usuarioRepository.findById(1)).thenReturn(Optional.of(u));
        when(passwordEncoder.matches("Senha123", "hash")).thenReturn(true);

        service.excluir(1, "Senha123");

        verify(vendaRepository).desvincularUsuario(1);
        verify(movimentacaoRepository).desvincularUsuario(1);
        verify(usuarioRepository).delete(u);
    }

    @Test
    @DisplayName("excluir com a senha errada não apaga nada")
    void excluirSenhaErrada() {
        when(usuarioRepository.findById(1)).thenReturn(Optional.of(usuario(1, "a@a.com")));
        when(passwordEncoder.matches("x", "hash")).thenReturn(false);

        assertThatThrownBy(() -> service.excluir(1, "x")).isInstanceOf(ValidacaoException.class);
        verify(usuarioRepository, never()).delete(any());
        verify(vendaRepository, never()).desvincularUsuario(any());
    }
}
