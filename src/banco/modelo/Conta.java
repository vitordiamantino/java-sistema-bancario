package banco.modelo;

import banco.excecoes.SaldoInsuficienteException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public abstract class Conta {

    private static int contadorNumero = 1000;

    private final String numero;
    private final String titular;
    protected double saldo;
    private final List<String> extrato;
    private final LocalDateTime dataCriacao;

    protected static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public Conta(String titular, double saldoInicial) {
        this.numero = String.valueOf(++contadorNumero);
        this.titular = titular;
        this.saldo = saldoInicial;
        this.extrato = new ArrayList<>();
        this.dataCriacao = LocalDateTime.now();
        registrar("Conta aberta com saldo inicial de R$ " + String.format("%.2f", saldoInicial));
    }

    // Método abstrato: cada filho OBRIGATORIAMENTE implementa do seu jeito
    public abstract void sacar(double valor) throws SaldoInsuficienteException;

    public abstract String getTipo();

    public void depositar(double valor) {
        if (valor <= 0) throw new IllegalArgumentException("Valor de depósito deve ser positivo.");
        saldo += valor;
        registrar(String.format("Depósito: + R$ %.2f | Saldo: R$ %.2f", valor, saldo));
    }

    public void transferir(double valor, Conta destino) throws SaldoInsuficienteException {
        // Polimorfismo: chama o sacar() da subclasse correta
        this.sacar(valor);
        destino.depositar(valor);
        registrar(String.format("Transferência enviada para conta %s: - R$ %.2f", destino.getNumero(), valor));
        destino.registrar(String.format("Transferência recebida da conta %s: + R$ %.2f", this.numero, valor));
    }

    protected void registrar(String descricao) {
        extrato.add("[" + LocalDateTime.now().format(FMT) + "] " + descricao);
    }

    public List<String> getExtrato() { return new ArrayList<>(extrato); }
    public String getNumero()        { return numero; }
    public String getTitular()       { return titular; }
    public double getSaldo()         { return saldo; }
    public LocalDateTime getDataCriacao() { return dataCriacao; }

    @Override
    public String toString() {
        return String.format("[%s] Conta %s | %s | Saldo: R$ %.2f", getTipo(), numero, titular, saldo);
    }
}
