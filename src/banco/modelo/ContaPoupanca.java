package banco.modelo;

import banco.excecoes.SaldoInsuficienteException;

public class ContaPoupanca extends Conta {

    private final double taxaRendimento; // ex: 0.005 = 0.5% ao mês

    public ContaPoupanca(String titular, double saldoInicial, double taxaRendimento) {
        super(titular, saldoInicial);
        this.taxaRendimento = taxaRendimento;
    }

    // Sobrescreve o sacar() — sem cheque especial, só o saldo disponível
    @Override
    public void sacar(double valor) throws SaldoInsuficienteException {
        if (valor <= 0) throw new IllegalArgumentException("Valor de saque deve ser positivo.");
        if (valor > saldo) {
            throw new SaldoInsuficienteException(saldo, valor);
        }
        saldo -= valor;
        registrar(String.format("Saque: - R$ %.2f | Saldo: R$ %.2f", valor, saldo));
    }

    public void aplicarRendimento() {
        double rendimento = saldo * taxaRendimento;
        saldo += rendimento;
        registrar(String.format("Rendimento (%.1f%%): + R$ %.2f | Saldo: R$ %.2f",
                taxaRendimento * 100, rendimento, saldo));
    }

    @Override
    public String getTipo() { return "Poupança"; }

    public double getTaxaRendimento() { return taxaRendimento; }

    @Override
    public String toString() {
        return super.toString() + String.format(" | Rendimento: %.1f%% a.m.", taxaRendimento * 100);
    }
}
