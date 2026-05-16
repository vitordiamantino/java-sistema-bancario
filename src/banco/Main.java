package banco;

import banco.servico.Banco;
import banco.ui.BancoUI;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        Banco banco = new Banco("Banco Digital");

        // Contas de exemplo para já ter dados ao abrir
        banco.abrirContaCorrente("Vitor Oliveira", 1500.00, 500.00);
        banco.abrirContaCorrente("Ana Paula", 800.00, 300.00);
        banco.abrirContaPoupanca("Carlos Silva", 3000.00, 0.005);

        SwingUtilities.invokeLater(() -> new BancoUI(banco).setVisible(true));
    }
}
