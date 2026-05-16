package banco.servico;

import banco.excecoes.ContaNaoEncontradaException;
import banco.excecoes.SaldoInsuficienteException;
import banco.modelo.Conta;
import banco.modelo.ContaCorrente;
import banco.modelo.ContaPoupanca;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Banco {

    private final String nome;
    // HashMap: busca por número de conta em O(1)
    private final Map<String, Conta> contas = new HashMap<>();

    public Banco(String nome) {
        this.nome = nome;
    }

    public ContaCorrente abrirContaCorrente(String titular, double saldoInicial, double limite) {
        ContaCorrente conta = new ContaCorrente(titular, saldoInicial, limite);
        contas.put(conta.getNumero(), conta);
        return conta;
    }

    public ContaPoupanca abrirContaPoupanca(String titular, double saldoInicial, double taxaRendimento) {
        ContaPoupanca conta = new ContaPoupanca(titular, saldoInicial, taxaRendimento);
        contas.put(conta.getNumero(), conta);
        return conta;
    }

    // Retorna Conta (polimorfismo) — quem chama não precisa saber o tipo
    public Conta buscarConta(String numero) throws ContaNaoEncontradaException {
        Conta conta = contas.get(numero);
        if (conta == null) throw new ContaNaoEncontradaException(numero);
        return conta;
    }

    public void depositar(String numero, double valor) throws ContaNaoEncontradaException {
        buscarConta(numero).depositar(valor);
    }

    public void sacar(String numero, double valor)
            throws ContaNaoEncontradaException, SaldoInsuficienteException {
        buscarConta(numero).sacar(valor);
    }

    public void transferir(String numeroOrigem, String numeroDestino, double valor)
            throws ContaNaoEncontradaException, SaldoInsuficienteException {
        Conta origem = buscarConta(numeroOrigem);
        Conta destino = buscarConta(numeroDestino);
        origem.transferir(valor, destino);
    }

    public void aplicarRendimentos() {
        for (Conta conta : contas.values()) {
            // instanceof verifica o tipo, depois fazemos o cast explícito
            if (conta instanceof ContaPoupanca) {
                ((ContaPoupanca) conta).aplicarRendimento();
            } else if (conta instanceof ContaCorrente) {
                ((ContaCorrente) conta).aplicarRendimento();
            }
        }
    }

    public List<Conta> listarContas() {
        return new ArrayList<>(contas.values());
    }

    public String getNome() { return nome; }
    public int getTotalContas() { return contas.size(); }
}
