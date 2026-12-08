package school.sptech.vastiny_projeto.Service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import school.sptech.vastiny_projeto.Enums.TipoCliente;
import school.sptech.vastiny_projeto.Exception.NaoEncontradoException;
import school.sptech.vastiny_projeto.Repository.ClienteRepository;
import school.sptech.vastiny_projeto.Repository.ClienteVersaoRepository;
import school.sptech.vastiny_projeto.Repository.VendaRepository;
import school.sptech.vastiny_projeto.entity.Cliente;
import school.sptech.vastiny_projeto.entity.ClienteVersao;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static school.sptech.vastiny_projeto.Fixtures.cliente;

@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    @Mock
    private ClienteRepository clienteRepository;
    @Mock
    private ClienteVersaoRepository clienteVersaoRepository;
    @Mock
    private VendaRepository vendaRepository;
    @InjectMocks
    private ClienteService service;

    @Test
    @DisplayName("listar devolve todos os clientes")
    void listar() {
        when(clienteRepository.findAll()).thenReturn(List.of(cliente(1, TipoCliente.EMPRESA)));
        assertThat(service.listar()).hasSize(1);
    }

    @Test
    @DisplayName("buscarPorId devolve o cliente ou lança 404")
    void buscarPorId() {
        when(clienteRepository.findById(1)).thenReturn(Optional.of(cliente(1, TipoCliente.EMPRESA)));
        when(clienteRepository.findById(2)).thenReturn(Optional.empty());

        assertThat(service.buscarPorId(1).getId()).isEqualTo(1);
        assertThatThrownBy(() -> service.buscarPorId(2))
                .isInstanceOf(NaoEncontradoException.class)
                .hasMessage("Cliente não encontrado");
    }

    @Test
    @DisplayName("criar preenche data, tipo PF e descrição vazia por padrão e grava a primeira versão")
    void criarComPadroes() {
        Cliente novo = new Cliente(null, "João", "(11) 90000-0000", null, null, null);
        when(clienteRepository.save(novo)).thenAnswer(inv -> {
            novo.setId(10);
            return novo;
        });

        Cliente salvo = service.criar(novo);

        assertThat(salvo.getDataCadastro()).isNotNull();
        assertThat(salvo.getTipo()).isEqualTo(TipoCliente.PESSOA_FISICA);
        assertThat(salvo.getDescricao()).isEmpty();
        ArgumentCaptor<ClienteVersao> versao = ArgumentCaptor.forClass(ClienteVersao.class);
        verify(clienteVersaoRepository).save(versao.capture());
        assertThat(versao.getValue().getCliente()).isSameAs(salvo);
        assertThat(versao.getValue().getNome()).isEqualTo("João");
        assertThat(versao.getValue().getDataAlteracao()).isEqualTo(LocalDate.now());
    }

    @Test
    @DisplayName("criar mantém o tipo EMPRESA e a descrição informados")
    void criarEmpresa() {
        Cliente novo = new Cliente(null, "Oficina", "(11) 3000-0000", "Frota", TipoCliente.EMPRESA, null);
        when(clienteRepository.save(novo)).thenReturn(novo);

        Cliente salvo = service.criar(novo);

        assertThat(salvo.getTipo()).isEqualTo(TipoCliente.EMPRESA);
        assertThat(salvo.getDescricao()).isEqualTo("Frota");
    }

    @Test
    @DisplayName("atualizar tira espaços, salva e grava nova versão quando os dados mudam")
    void atualizarComMudanca() {
        Cliente banco = cliente(1, TipoCliente.PESSOA_FISICA);
        when(clienteRepository.findById(1)).thenReturn(Optional.of(banco));
        when(clienteRepository.save(banco)).thenReturn(banco);

        Cliente dados = new Cliente(null, "  Novo Nome  ", " (11) 1111-1111 ", "  obs  ", TipoCliente.PESSOA_FISICA, null);
        Cliente resultado = service.atualizar(1, dados);

        assertThat(resultado.getNome()).isEqualTo("Novo Nome");
        assertThat(resultado.getTelefone()).isEqualTo("(11) 1111-1111");
        assertThat(resultado.getDescricao()).isEqualTo("obs");
        verify(clienteVersaoRepository).save(any(ClienteVersao.class));
    }

    @Test
    @DisplayName("atualizar com os mesmos dados não grava nova versão")
    void atualizarSemMudanca() {
        Cliente banco = cliente(1, TipoCliente.PESSOA_FISICA);
        when(clienteRepository.findById(1)).thenReturn(Optional.of(banco));
        when(clienteRepository.save(banco)).thenReturn(banco);

        Cliente dados = new Cliente(null, banco.getNome(), banco.getTelefone(), "", TipoCliente.PESSOA_FISICA, null);
        service.atualizar(1, dados);

        verify(clienteVersaoRepository, never()).save(any());
    }

    @Test
    @DisplayName("atualizar mudando só o tipo (pessoa física para empresa) grava nova versão")
    void atualizarSoTipo() {
        Cliente banco = cliente(1, TipoCliente.PESSOA_FISICA);
        when(clienteRepository.findById(1)).thenReturn(Optional.of(banco));
        when(clienteRepository.save(banco)).thenReturn(banco);

        service.atualizar(1, new Cliente(null, banco.getNome(), banco.getTelefone(), "", TipoCliente.EMPRESA, null));

        ArgumentCaptor<ClienteVersao> versao = ArgumentCaptor.forClass(ClienteVersao.class);
        verify(clienteVersaoRepository).save(versao.capture());
        assertThat(versao.getValue().getTipo()).isEqualTo(TipoCliente.EMPRESA);
    }

    @Test
    @DisplayName("atualizar sem tipo nem descrição usa PF e descrição vazia")
    void atualizarSemTipo() {
        Cliente banco = cliente(1, TipoCliente.EMPRESA);
        when(clienteRepository.findById(1)).thenReturn(Optional.of(banco));
        when(clienteRepository.save(banco)).thenReturn(banco);

        Cliente resultado = service.atualizar(1, new Cliente(null, "Outro", "123", null, null, null));

        assertThat(resultado.getTipo()).isEqualTo(TipoCliente.PESSOA_FISICA);
        assertThat(resultado.getDescricao()).isEmpty();
    }

    @Test
    @DisplayName("atualizar cliente inexistente lança 404")
    void atualizarInexistente() {
        when(clienteRepository.findById(1)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.atualizar(1, cliente(null, TipoCliente.EMPRESA)))
                .isInstanceOf(NaoEncontradoException.class);
    }

    @Test
    @DisplayName("excluir tira o cliente das vendas, apaga as versões e depois o cliente")
    void excluir() {
        Cliente c = cliente(1, TipoCliente.EMPRESA);
        when(clienteRepository.findById(1)).thenReturn(Optional.of(c));

        service.excluir(1);

        var ordem = inOrder(vendaRepository, clienteVersaoRepository, clienteRepository);
        ordem.verify(vendaRepository).desvincularCliente(1);
        ordem.verify(clienteVersaoRepository).deleteByClienteId(1);
        ordem.verify(clienteRepository).delete(c);
    }

    @Test
    @DisplayName("listarVersoes devolve as versões em ordem de id")
    void listarVersoes() {
        when(clienteVersaoRepository.findAllByOrderByIdAsc()).thenReturn(List.of(new ClienteVersao()));
        assertThat(service.listarVersoes()).hasSize(1);
    }
}
