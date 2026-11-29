package school.sptech.vastiny_projeto.entity;

import jakarta.persistence.*;
import school.sptech.vastiny_projeto.Enums.StatusVenda;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Carrinho (status ABERTA) ou venda concluída (FINALIZADA). Os totais não ficam no banco: são somas
 * dos itens, calculadas no VendaMapper. `numeroVenda` só existe depois de finalizar.
 */
@Entity
public class Venda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(unique = true)
    private Integer numeroVenda;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusVenda status;

    @Column(nullable = false)
    private LocalDateTime dataCriacao;

    private LocalDateTime dataFinalizacao;

    @ManyToOne
    @JoinColumn(name = "fkCliente")
    private Cliente cliente;

    /** Nome do cliente guardado na venda: continua aparecendo se o cliente for excluído. */
    private String clienteNome;

    /** Opcional: excluir a conta não apaga as vendas, só tira o vínculo. */
    @ManyToOne
    @JoinColumn(name = "fkUsuario")
    private Usuario usuario;

    @OneToMany(mappedBy = "venda", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<ItemVenda> itens = new ArrayList<>();

    public Venda() {
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getNumeroVenda() { return numeroVenda; }
    public void setNumeroVenda(Integer numeroVenda) { this.numeroVenda = numeroVenda; }

    public StatusVenda getStatus() { return status; }
    public void setStatus(StatusVenda status) { this.status = status; }

    public LocalDateTime getDataCriacao() { return dataCriacao; }
    public void setDataCriacao(LocalDateTime dataCriacao) { this.dataCriacao = dataCriacao; }

    public LocalDateTime getDataFinalizacao() { return dataFinalizacao; }
    public void setDataFinalizacao(LocalDateTime dataFinalizacao) { this.dataFinalizacao = dataFinalizacao; }

    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }

    public String getClienteNome() { return clienteNome; }
    public void setClienteNome(String clienteNome) { this.clienteNome = clienteNome; }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    public List<ItemVenda> getItens() { return itens; }
    public void setItens(List<ItemVenda> itens) { this.itens = itens; }
}
