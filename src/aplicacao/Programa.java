package aplicacao;

import entidades.*;
import entidades.enums.EstadoPagamento;
import entidades.enums.TipoCliente;
import exception.RegraDeNegocioException;

import java.util.List;

public class Programa {

    /*
    Percorro os pedidos e somo o valor final somente dos pagamentos que estão QUITADO.
    O cálculo usa o método de Pagamento, que aplica a regra específica de cada modalidade.
    */
    private static double calcularFaturamento(List<Pedido> pedidos) {
        double faturamento = 0.0;

        for (Pedido pedido : pedidos) {
            Pagamento pagamento = pedido.getPagamento();

            if (pagamento != null && pagamento.getEstado() == EstadoPagamento.QUITADO) {
                faturamento += pagamento.calcularValorFinal(pedido.getTotal());
            }
        }
        return faturamento;
    }
    public static void main(String[] args) {
        Estado estadoGo = new Estado("Goiás");
        Cidade goiania = estadoGo.adicionarCidade("Goiânia");
        Cidade anapolis = estadoGo.adicionarCidade("Anápolis");

        Categoria informatica = new Categoria("Informática");
        Categoria livros = new Categoria("Livros");

        Produto notebook = new Produto("Notebook", 3500.0, informatica);
        Produto mouse = new Produto("Mouse", 80.0, informatica);
        Produto javaIniciantes = new Produto("Java para Iniciantes", 120.0, livros);
        javaIniciantes.adicionarCategoria(informatica);

        Cliente maria = new Cliente("Maria", "maria@gmail.com.br", "712591", TipoCliente.PESSOA_FISICA);
        maria.adicionarTelefone("62981503338");
        maria.adicionarTelefone("62981503331");
        Endereco enderecoMariaGoiania = maria.adicionarEndereco("Avenida", "6262", "Centro", "Setor Serrinha","74610190", goiania);
        Endereco enderecoMariaAnapolis = maria.adicionarEndereco("Avenida", "6161", "Periferia", "Novo Mundo","74611010", anapolis);

        Cliente lojaXyz = new Cliente("Loja XYZ", "lojaxyz@gmail.com", "2042041042",TipoCliente.PESSOA_JURIDICA);
        lojaXyz.adicionarTelefone("62981503348");
        Endereco enderecoLoja = lojaXyz.adicionarEndereco("Logradouro", "32", null, "Favela da Rocinha","74610199", goiania);

        Pedido pedido1 = new Pedido(maria, enderecoMariaAnapolis);
        pedido1.adicionarItem(notebook, 1, 0.0);
        pedido1.adicionarItem(mouse, 2, 10.0);
        pedido1.adicionarItem(mouse, 1, 10.0);

        Pedido pedido2 = new Pedido(lojaXyz, enderecoLoja);
        pedido2.adicionarItem(javaIniciantes, 10, 20.0);


        PagamentoComCartao pagamentoCartao =
                new PagamentoComCartao(pedido1, 6);
        pedido1.setPagamento(pagamentoCartao);

        PagamentoComBoleto pagamentoBoleto =
                new PagamentoComBoleto(pedido2, "10/12/2026 00:00:00");
        pedido2.setPagamento(pagamentoBoleto);

        pagamentoBoleto.alterarEstadoParaQuitado();


        List<Pedido> pedidos = List.of(pedido1, pedido2);
        double faturamentos = calcularFaturamento(pedidos);

        try {
            new Cliente("Maria", "teste@gmail.com", "712591",TipoCliente.PESSOA_FISICA);
        } catch (RegraDeNegocioException e) {
            System.out.println("Erro: " + e.getMessage());
        }

        try {
            new Pedido(maria, enderecoLoja);
        } catch (RegraDeNegocioException e) {
            System.out.println("Erro: " + e.getMessage());
        }

        try {
            pedido1.adicionarItem(mouse, 0, 5.0);
        } catch (RegraDeNegocioException e) {
            System.out.println("Erro: " + e.getMessage());
        }

        try {
            new PagamentoComCartao(pedido1, 15);
        } catch (RegraDeNegocioException e) {
            System.out.println("Erro: " + e.getMessage());
        }

        // O preço atual muda; o preço já gravado no item do pedido permanece.
        mouse.setPreco(90.0);

        System.out.println();

        System.out.println("Total do pedido 1: R$ " + pedido1.getTotal());
        System.out.println("Valor final do pedido 1: R$ " + pagamentoCartao.calcularValorFinal(pedido1.getTotal()));

        System.out.println("Total do pedido 2: R$ " + pedido2.getTotal());
        System.out.println("Valor final do pedido 2: R$ " + pagamentoBoleto.calcularValorFinal(pedido2.getTotal()));

        System.out.println();
        System.out.println(pedido1.imprimir());
        System.out.println();
        System.out.println(pedido2.imprimir());

        System.out.println();
        System.out.println("Pedidos de Maria:");
        for (Pedido pedido : maria.getPedidos()) {
            System.out.println(pedido.imprimir());
        }

        System.out.println("Faturamento: R$ " + String.format("%.2f", faturamentos));

    }

}