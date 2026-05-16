package banco.modelo;

import banco.excecoes.SaldoInsuficienteException;

public class ContaCorrente extends Conta {

    private final double limite;

    public ContaCorrente(String titular, double saldoInicial, double limite) {
        super(titular, saldoInicial);
        this.limite = limite;
    }

    // Sobrescreve o sacar() — pode usar o cheque especial
    @Override
    public void sacar(double valor) throws SaldoInsuficienteException {
        if (valor <= 0) throw new IllegalArgumentException("Valor de saque deve ser positivo.");
        double disponivel = saldo + limite;
        if (valor > disponivel) {
            throw new SaldoInsuficienteException(disponivel, valor);
        }
        saldo -= valor;
        registrar(String.format("Saque: - R$ %.2f | Saldo: R$ %.2f", valor, saldo));
    }

    public void aplicarRendimento() {
        // Conta corrente não rende, mas cobra taxa mensal de R$ 12,00
        double taxa = 12.00;
        saldo -= taxa;
        registrar(String.format("Taxa mensal debitada: - R$ %.2f | Saldo: R$ %.2f", taxa, saldo));
    }

    @Override
    public String getTipo() { return "Corrente"; }

    public double getLimite() { return limite; }

    @Override
    public String toString() {
        return super.toString() + String.format(" | Limite: R$ %.2f", limite);
    }
}
