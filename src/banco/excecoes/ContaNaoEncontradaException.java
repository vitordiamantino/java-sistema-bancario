package banco.excecoes;

public class ContaNaoEncontradaException extends Exception {

    public ContaNaoEncontradaException(String numeroConta) {
        super("Conta não encontrada: " + numeroConta);
    }
}
