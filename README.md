# Sistema Bancário em Java (Swing)

Sistema bancário desktop com interface gráfica desenvolvido em Java, demonstrando os principais pilares da Programação Orientada a Objetos.

## Funcionalidades

- Abrir conta corrente (com limite de cheque especial) ou poupança
- Depositar e sacar com validações
- Transferência entre contas
- Extrato detalhado com histórico de transações
- Simulação mensal (rendimento na poupança / taxa na conta corrente)

## Tecnologias

- Java 21
- Swing (interface gráfica)

## Como executar

### Pré-requisitos
- JDK 21 instalado

### Compilar
```bash
javac -d out -sourcepath src src/banco/Main.java
```

### Rodar
```bash
java -cp out banco.Main
```

## Estrutura do projeto

```
src/banco/
├── Main.java
├── modelo/
│   ├── Conta.java           # Classe abstrata base
│   ├── ContaCorrente.java   # Herda de Conta, tem cheque especial
│   └── ContaPoupanca.java   # Herda de Conta, tem rendimento mensal
├── excecoes/
│   ├── SaldoInsuficienteException.java
│   └── ContaNaoEncontradaException.java
├── servico/
│   └── Banco.java           # Gerencia todas as contas
└── ui/
    └── BancoUI.java         # Interface gráfica
```

## Conceitos aplicados

- **Herança**: `ContaCorrente` e `ContaPoupanca` estendem `Conta`
- **Polimorfismo**: método `sacar()` com comportamento diferente em cada subclasse
- **Encapsulamento**: atributos privados/protected com acesso via métodos
- **Exceções customizadas**: erros com mensagens específicas
- **Collections**: `HashMap` para busca eficiente de contas
