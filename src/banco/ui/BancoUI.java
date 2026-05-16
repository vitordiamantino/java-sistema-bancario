package banco.ui;

import banco.excecoes.ContaNaoEncontradaException;
import banco.excecoes.SaldoInsuficienteException;
import banco.modelo.Conta;
import banco.modelo.ContaCorrente;
import banco.modelo.ContaPoupanca;
import banco.servico.Banco;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class BancoUI extends JFrame {

    // Paleta de cores
    private static final Color COR_FUNDO       = new Color(245, 247, 250);
    private static final Color COR_PAINEL       = Color.WHITE;
    private static final Color COR_PRIMARIA     = new Color(37, 99, 235);
    private static final Color COR_SUCESSO      = new Color(22, 163, 74);
    private static final Color COR_PERIGO       = new Color(220, 38, 38);
    private static final Color COR_AVISO        = new Color(217, 119, 6);
    private static final Color COR_TEXTO        = new Color(30, 30, 30);
    private static final Color COR_TEXTO_CLARO  = new Color(107, 114, 128);

    private final Banco banco;

    // Componentes principais
    private JTable tabelaContas;
    private DefaultTableModel modeloTabela;
    private JTextArea areaExtrato;
    private JLabel labelStatus;

    public BancoUI(Banco banco) {
        this.banco = banco;
        configurarJanela();
        construirLayout();
        atualizarTabela();
    }

    // ── Configuração da janela principal ──────────────────────────────────────

    private void configurarJanela() {
        setTitle("Sistema Bancário — " + banco.getNome());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 620);
        setMinimumSize(new Dimension(800, 550));
        setLocationRelativeTo(null);
        getContentPane().setBackground(COR_FUNDO);
        setLayout(new BorderLayout(10, 10));
    }

    // ── Layout geral: topo + centro + rodapé ──────────────────────────────────

    private void construirLayout() {
        add(construirTopo(), BorderLayout.NORTH);
        add(construirCentro(), BorderLayout.CENTER);
        add(construirRodape(), BorderLayout.SOUTH);
    }

    private JPanel construirTopo() {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setBackground(COR_PRIMARIA);
        painel.setBorder(new EmptyBorder(14, 20, 14, 20));

        JLabel titulo = new JLabel(banco.getNome());
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titulo.setForeground(Color.WHITE);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botoes.setOpaque(false);
        botoes.add(criarBotaoTopo("Nova Conta", COR_SUCESSO, e -> abrirDialogNovaConta()));
        botoes.add(criarBotaoTopo("Simular Mês", COR_AVISO, e -> simularMes()));

        painel.add(titulo, BorderLayout.WEST);
        painel.add(botoes, BorderLayout.EAST);
        return painel;
    }

    // ── Centro: tabela de contas (esquerda) + extrato (direita) ──────────────

    private JSplitPane construirCentro() {
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                construirPainelContas(), construirPainelExtrato());
        split.setDividerLocation(480);
        split.setBorder(new EmptyBorder(0, 10, 0, 10));
        split.setBackground(COR_FUNDO);
        return split;
    }

    private JPanel construirPainelContas() {
        JPanel painel = new JPanel(new BorderLayout(0, 8));
        painel.setBackground(COR_FUNDO);
        painel.setBorder(new EmptyBorder(10, 0, 0, 5));

        // Cabeçalho
        JLabel label = new JLabel("Contas Cadastradas");
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(COR_TEXTO);

        // Tabela — DefaultTableModel controla linhas/colunas dinamicamente
        String[] colunas = {"Nº", "Titular", "Tipo", "Saldo"};
        modeloTabela = new DefaultTableModel(colunas, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; } // somente leitura
        };
        tabelaContas = new JTable(modeloTabela);
        tabelaContas.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabelaContas.setRowHeight(28);
        tabelaContas.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tabelaContas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelaContas.setBackground(COR_PAINEL);
        tabelaContas.setGridColor(new Color(229, 231, 235));

        // Quando seleciona uma linha, carrega o extrato da conta
        tabelaContas.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) carregarExtratoSelecionado();
        });

        JScrollPane scroll = new JScrollPane(tabelaContas);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(209, 213, 219)));

        // Botões de operação
        JPanel botoesOp = new JPanel(new GridLayout(1, 3, 6, 0));
        botoesOp.setOpaque(false);
        botoesOp.add(criarBotaoOp("Depositar",   COR_SUCESSO,  e -> abrirDialogDeposito()));
        botoesOp.add(criarBotaoOp("Sacar",        COR_PERIGO,   e -> abrirDialogSaque()));
        botoesOp.add(criarBotaoOp("Transferir",   COR_PRIMARIA, e -> abrirDialogTransferencia()));

        painel.add(label,    BorderLayout.NORTH);
        painel.add(scroll,   BorderLayout.CENTER);
        painel.add(botoesOp, BorderLayout.SOUTH);
        return painel;
    }

    private JPanel construirPainelExtrato() {
        JPanel painel = new JPanel(new BorderLayout(0, 8));
        painel.setBackground(COR_FUNDO);
        painel.setBorder(new EmptyBorder(10, 5, 0, 0));

        JLabel label = new JLabel("Extrato");
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(COR_TEXTO);

        areaExtrato = new JTextArea();
        areaExtrato.setEditable(false);
        areaExtrato.setFont(new Font("Consolas", Font.PLAIN, 12));
        areaExtrato.setBackground(COR_PAINEL);
        areaExtrato.setForeground(COR_TEXTO);
        areaExtrato.setBorder(new EmptyBorder(8, 8, 8, 8));
        areaExtrato.setText("Selecione uma conta para ver o extrato.");

        JScrollPane scroll = new JScrollPane(areaExtrato);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(209, 213, 219)));

        painel.add(label,  BorderLayout.NORTH);
        painel.add(scroll, BorderLayout.CENTER);
        return painel;
    }

    private JPanel construirRodape() {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setBackground(new Color(229, 231, 235));
        painel.setBorder(new EmptyBorder(6, 16, 6, 16));

        labelStatus = new JLabel("Pronto.");
        labelStatus.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        labelStatus.setForeground(COR_TEXTO_CLARO);

        painel.add(labelStatus, BorderLayout.WEST);
        return painel;
    }

    // ── Diálogos de operação ──────────────────────────────────────────────────

    private void abrirDialogNovaConta() {
        // Painel do formulário
        JPanel form = new JPanel(new GridLayout(5, 2, 8, 8));
        JTextField campoTitular   = new JTextField();
        JTextField campoSaldo     = new JTextField("0.00");
        JComboBox<String> tipoConta = new JComboBox<>(new String[]{"Corrente", "Poupança"});
        JTextField campoLimite    = new JTextField("500.00");
        JTextField campoTaxa      = new JTextField("0.5");

        form.add(new JLabel("Titular:")); form.add(campoTitular);
        form.add(new JLabel("Saldo inicial (R$):")); form.add(campoSaldo);
        form.add(new JLabel("Tipo:")); form.add(tipoConta);
        form.add(new JLabel("Limite cheque especial (R$):")); form.add(campoLimite);
        form.add(new JLabel("Taxa rendimento (% a.m.):")); form.add(campoTaxa);

        // Habilita/desabilita campos conforme o tipo selecionado
        tipoConta.addActionListener(e -> {
            boolean isCorrente = tipoConta.getSelectedItem().equals("Corrente");
            campoLimite.setEnabled(isCorrente);
            campoTaxa.setEnabled(!isCorrente);
        });

        int resultado = JOptionPane.showConfirmDialog(this, form, "Nova Conta",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (resultado != JOptionPane.OK_OPTION) return;

        try {
            String titular = campoTitular.getText().trim();
            if (titular.isEmpty()) throw new IllegalArgumentException("Informe o nome do titular.");
            double saldo = Double.parseDouble(campoSaldo.getText().replace(",", "."));

            Conta novaConta;
            if (tipoConta.getSelectedItem().equals("Corrente")) {
                double limite = Double.parseDouble(campoLimite.getText().replace(",", "."));
                novaConta = banco.abrirContaCorrente(titular, saldo, limite);
            } else {
                double taxa = Double.parseDouble(campoTaxa.getText().replace(",", ".")) / 100.0;
                novaConta = banco.abrirContaPoupanca(titular, saldo, taxa);
            }

            atualizarTabela();
            status("Conta " + novaConta.getNumero() + " aberta para " + novaConta.getTitular(), COR_SUCESSO);
        } catch (NumberFormatException ex) {
            erro("Valor inválido. Use ponto ou vírgula como separador decimal.");
        } catch (IllegalArgumentException ex) {
            erro(ex.getMessage());
        }
    }

    private void abrirDialogDeposito() {
        Conta conta = getContaSelecionada();
        if (conta == null) return;
        String input = JOptionPane.showInputDialog(this,
                "Valor do depósito para " + conta.getTitular() + ":", "Depositar", JOptionPane.PLAIN_MESSAGE);
        if (input == null) return;
        try {
            banco.depositar(conta.getNumero(), Double.parseDouble(input.replace(",", ".")));
            atualizarTabela();
            carregarExtratoSelecionado();
            status("Depósito realizado na conta " + conta.getNumero(), COR_SUCESSO);
        } catch (NumberFormatException ex) {
            erro("Valor inválido.");
        } catch (ContaNaoEncontradaException ex) {
            erro(ex.getMessage());
        }
    }

    private void abrirDialogSaque() {
        Conta conta = getContaSelecionada();
        if (conta == null) return;
        String input = JOptionPane.showInputDialog(this,
                "Valor do saque da conta " + conta.getTitular() + ":", "Sacar", JOptionPane.PLAIN_MESSAGE);
        if (input == null) return;
        try {
            banco.sacar(conta.getNumero(), Double.parseDouble(input.replace(",", ".")));
            atualizarTabela();
            carregarExtratoSelecionado();
            status("Saque realizado na conta " + conta.getNumero(), COR_SUCESSO);
        } catch (NumberFormatException ex) {
            erro("Valor inválido.");
        } catch (ContaNaoEncontradaException | SaldoInsuficienteException ex) {
            erro(ex.getMessage());
        }
    }

    private void abrirDialogTransferencia() {
        Conta origem = getContaSelecionada();
        if (origem == null) return;

        List<Conta> todasContas = banco.listarContas();
        String[] opcoes = todasContas.stream()
                .filter(c -> !c.getNumero().equals(origem.getNumero()))
                .map(c -> c.getNumero() + " — " + c.getTitular())
                .toArray(String[]::new);

        if (opcoes.length == 0) {
            erro("Não há outras contas para transferir.");
            return;
        }

        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
        JComboBox<String> destino = new JComboBox<>(opcoes);
        JTextField valor = new JTextField();
        form.add(new JLabel("Conta destino:")); form.add(destino);
        form.add(new JLabel("Valor (R$):")); form.add(valor);

        int res = JOptionPane.showConfirmDialog(this, form,
                "Transferência de " + origem.getTitular(), JOptionPane.OK_CANCEL_OPTION);
        if (res != JOptionPane.OK_OPTION) return;

        try {
            String numeroDestino = ((String) destino.getSelectedItem()).split(" — ")[0];
            banco.transferir(origem.getNumero(), numeroDestino,
                    Double.parseDouble(valor.getText().replace(",", ".")));
            atualizarTabela();
            carregarExtratoSelecionado();
            status("Transferência realizada com sucesso.", COR_SUCESSO);
        } catch (NumberFormatException ex) {
            erro("Valor inválido.");
        } catch (ContaNaoEncontradaException | SaldoInsuficienteException ex) {
            erro(ex.getMessage());
        }
    }

    private void simularMes() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Aplicar rendimentos/taxas mensais em todas as contas?",
                "Simular Mês", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        banco.aplicarRendimentos();
        atualizarTabela();
        carregarExtratoSelecionado();
        status("Rendimentos e taxas mensais aplicados.", COR_AVISO);
    }

    // ── Utilitários de UI ─────────────────────────────────────────────────────

    private void atualizarTabela() {
        modeloTabela.setRowCount(0); // limpa todas as linhas
        for (Conta c : banco.listarContas()) {
            modeloTabela.addRow(new Object[]{
                    c.getNumero(),
                    c.getTitular(),
                    c.getTipo(),
                    String.format("R$ %.2f", c.getSaldo())
            });
        }
    }

    private void carregarExtratoSelecionado() {
        int linha = tabelaContas.getSelectedRow();
        if (linha < 0) return;
        String numero = (String) modeloTabela.getValueAt(linha, 0);
        try {
            Conta conta = banco.buscarConta(numero);
            StringBuilder sb = new StringBuilder();
            sb.append("=== ").append(conta.getTitular()).append(" ===\n");
            sb.append("Conta: ").append(conta.getNumero())
              .append(" | Tipo: ").append(conta.getTipo())
              .append(" | Saldo: R$ ").append(String.format("%.2f", conta.getSaldo())).append("\n");
            if (conta instanceof ContaCorrente) {
                ContaCorrente cc = (ContaCorrente) conta;
                sb.append("Limite cheque especial: R$ ").append(String.format("%.2f", cc.getLimite())).append("\n");
            }
            if (conta instanceof ContaPoupanca) {
                ContaPoupanca cp = (ContaPoupanca) conta;
                sb.append("Taxa rendimento: ").append(String.format("%.1f%%", cp.getTaxaRendimento() * 100)).append(" a.m.\n");
            }
            sb.append("────────────────────────────────────────\n");
            conta.getExtrato().forEach(e -> sb.append(e).append("\n"));
            areaExtrato.setText(sb.toString());
            areaExtrato.setCaretPosition(0);
        } catch (ContaNaoEncontradaException ex) {
            erro(ex.getMessage());
        }
    }

    private Conta getContaSelecionada() {
        int linha = tabelaContas.getSelectedRow();
        if (linha < 0) {
            erro("Selecione uma conta na tabela primeiro.");
            return null;
        }
        String numero = (String) modeloTabela.getValueAt(linha, 0);
        try {
            return banco.buscarConta(numero);
        } catch (ContaNaoEncontradaException ex) {
            erro(ex.getMessage());
            return null;
        }
    }

    private void status(String msg, Color cor) {
        labelStatus.setText(msg);
        labelStatus.setForeground(cor);
    }

    private void erro(String msg) {
        status("Erro: " + msg, COR_PERIGO);
        JOptionPane.showMessageDialog(this, msg, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    private JButton criarBotaoTopo(String texto, Color cor, java.awt.event.ActionListener acao) {
        JButton btn = new JButton(texto);
        btn.setBackground(cor);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(6, 16, 6, 16));
        btn.addActionListener(acao);
        return btn;
    }

    private JButton criarBotaoOp(String texto, Color cor, java.awt.event.ActionListener acao) {
        JButton btn = criarBotaoTopo(texto, cor, acao);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return btn;
    }
}
