package entidades;

import exception.RegraDeNegocioException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Pedido implements Imprimivel {
    // Identificador único do pedido.
    private Integer id;
    // Momento em que o pedido foi criado (sem setter).
    private LocalDateTime instante;

    // Associações com os nomes do diagrama.
    private final List<ItemPedido> itens = new ArrayList<>();
    private Cliente cliente;
    private Endereco enderecoDeEntrega;
    private Pagamento pagamento;

    // Contador usado para gerar o próximo identificador do pedido.
    private static Integer proxOid = 1;
    // Formato usado ao converter a data e hora em texto.
    private static final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    /*
    O construtor recebe só os dados obrigatórios que já existem: cliente e endereço de entrega.
    Os itens entram depois, por adicionarItem(), e o pagamento por setPagamento().
    O endereço precisa ser um dos endereços do cliente do pedido.
     */
    public Pedido(Cliente cliente, Endereco enderecoDeEntrega) {
        if (cliente == null) {
            throw new RegraDeNegocioException("O cliente do pedido não pode ser nulo.");
        }
        if (enderecoDeEntrega == null) {
            throw new RegraDeNegocioException("O endereço de entrega não pode ser nulo.");
        }
        if (!cliente.equals(enderecoDeEntrega.getCliente())) {
            throw new RegraDeNegocioException("O endereço de entrega não pertence ao cliente do pedido.");
        }

        /*
        O pedido só pode ser criado quando o cliente já possui pelo menos um telefone
        e um endereço cadastrados.
        */
        if (cliente.getTelefones().isEmpty()) {
            throw new RegraDeNegocioException("O cliente não pode ficar sem telefone.");
        }

        if (cliente.getEnderecos().isEmpty()) {
            throw new RegraDeNegocioException("O cliente não pode ficar sem endereço.");
        }
        this.cliente = cliente;
        this.enderecoDeEntrega = enderecoDeEntrega;
        this.instante = LocalDateTime.now();
        this.id = proxOid++;
        // Mantém a associação bidirecional: o cliente passa a conhecer este pedido.
        cliente.adicionarPedido(this);
    }

    public Integer getId() {
        return id;
    }

    public LocalDateTime getInstante() {
        return instante;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Endereco getEnderecoDeEntrega() {
        return enderecoDeEntrega;
    }

    public Pagamento getPagamento() {
        return pagamento;
    }

    /*
    O pagamento é criado com uma referência ao pedido e depois associado por este método.
    Verifico se ele não é nulo, se pertence a este pedido e se ainda não há outro pagamento associado.
    */
    public void setPagamento(Pagamento pagamento) {
        if (pagamento == null) {
            throw new RegraDeNegocioException("O pagamento não pode ser nulo.");
        }
        if (this.pagamento != null && this.pagamento != pagamento) {
            throw new RegraDeNegocioException("Esse pedido já tem um pagamento.");
        }
        if (pagamento.getPedido() != this) {
            throw new RegraDeNegocioException("O pagamento não pertence a este pedido.");
        }
        this.pagamento = pagamento;
    }

    // Retorna os itens em uma lista somente para leitura.
    public List<ItemPedido> getItens() {
        return Collections.unmodifiableList(itens);
    }

    /*
    Cria o item dentro do pedido (passando "this"). Se o produto já estiver no pedido,
    soma a quantidade no item que já existe, em vez de criar outro.
     */
    public void adicionarItem(Produto produto, Integer quantidade, Double desconto) {
        if (produto == null) {
            throw new RegraDeNegocioException("O produto não pode ser nulo.");
        }

        /*
        Valido o produto, o desconto e a quantidade antes de procurar o item na lista.
        Assim, as regras também são verificadas quando o produto já está no pedido.
        Se ele já estiver presente, somo a quantidade ao item existente.
        */
        if (desconto == null || desconto < 0 || desconto > produto.getPreco()) {
            throw new RegraDeNegocioException("O desconto deve estar entre zero e o preço do produto.");
        }
        if (quantidade == null || quantidade < 1) {
            throw new RegraDeNegocioException("A quantidade deve ser maior ou igual a 1.");
        }
        for (ItemPedido item : itens) {
            if (item.getProduto().equals(produto)) {
                item.setQuantidade(item.getQuantidade() + quantidade);
                return;
            }
        }
        itens.add(new ItemPedido(this, produto, quantidade, desconto));
    }

    // Soma dos subtotais dos itens.
    public Double getTotal() {
        double total = 0.0;
        for (ItemPedido item : itens) {
            total += item.getSubtotal();
        }
        return total;
    }

    /*
    O resumo é montado a partir de imprimir() de cada parte, usando Imprimivel como tipo,
    para que Pedido não conheça a formatação das outras classes.
     */

    /*
    Antes de montar o resumo, verifico se o pedido possui pelo menos um item e um pagamento.
    Depois, imprimo os dados do pedido, os itens, o pagamento com seu valor final e o endereço de entrega.
    */
    @Override
    public String imprimir() {

        if(itens.isEmpty()) {
            throw new RegraDeNegocioException("O pedido deve ter pelo menos um item.");
        }

        if (pagamento == null) {
            throw new RegraDeNegocioException("O pedido deve ter um pagamento.");
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Pedido n°: ").append(id).append("\n");
        sb.append("Data: ").append(instante.format(fmt)).append("\n");
        sb.append("Cliente: ").append(cliente.getNome()).append("\n");
        sb.append("Itens: ").append("\n");
            for (Imprimivel item : itens) {
                sb.append(" ").append(item.imprimir()).append("\n");
            }
            sb.append("Total: R$ ").append(String.format("%.2f", getTotal())).append("\n");

            sb.append(pagamento.imprimir()).append("\n");

            sb.append("Valor final: R$ ").append(String.format("%.2f", pagamento.calcularValorFinal(getTotal()))).append("\n");

            sb.append("Endereço: ").append(enderecoDeEntrega).append("\n");
            return sb.toString();
    }

    @Override
    public String toString() {
        return imprimir();
    }
}
