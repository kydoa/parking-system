package com.trabalhofinal;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.Map;

public class ServicoDeEstacionamento {

    private final Map<String, Cliente> clientes = new HashMap<>(); // cpf -> cliente
    private final Map<String, RegistroEstacionamento> veiculosNoPatio = new HashMap<>(); // placa -> registro

    // CADASTRAR CLIENTE
    public String cadastrarCliente(Cliente cliente) {
        if (cliente == null || cliente.getCpf() == null) {
            return "Cliente inválido!";
        }

        if (clientes.containsKey(cliente.getCpf())) {
            return "Cliente já cadastrado: " + cliente.getNome();
        }

        clientes.put(cliente.getCpf(), cliente);
        return "Cliente cadastrado: " + cliente.getNome();
    }

    // REGISTRA ENTRADA
    public String entrada(String placa, String cpfCliente) {

        if (placa == null || cpfCliente == null)
            return "Placa ou CPF inválido!";

        placa = placa.toUpperCase();

        Cliente cliente = clientes.get(cpfCliente);
        if (cliente == null)
            return "Cliente não encontrado!";

        // Verifica se o veículo pertence ao cliente
        if (!cliente.getVeiculos().contains(placa))
            return "Veículo " + placa + " não está cadastrado para o cliente " + cliente.getNome();

        // Verifica se o veículo já está no pátio
        if (veiculosNoPatio.containsKey(placa))
            return "O veículo " + placa + " já está no estacionamento!";

        // Verifica capacidade do estacionamento
        if (veiculosNoPatio.size() >= 500)
            return "Estacionamento cheio! Não é possível registrar nova entrada.";

        // Regras específicas por tipo de cliente
        if (cliente instanceof Estudante estudante) {

            boolean jaTemVeiculoNoPatio = veiculosNoPatio.values()
                    .stream()
                    .anyMatch(r -> r.getCliente().equals(estudante));

            if (jaTemVeiculoNoPatio)
                return "Estudante já possui um veículo no estacionamento!";

            if (estudante.getSaldoCreditos() < -15)
                return "Entrada recusada! Saldo devedor acima de R$ 15,00.";

            if (estudante.getSaldoCreditos() < 0)
                return String.format("Aviso: saldo devedor atual de R$ %.2f.", estudante.getSaldoCreditos());

            RegistroEstacionamento reg = new RegistroEstacionamento(placa, cliente);
            veiculosNoPatio.put(placa, reg);

            return "Estudante " + estudante.getNome() + " entrou com o veículo " + placa;
        }

        if (cliente instanceof Pucrs pucrs) {
            RegistroEstacionamento reg = new RegistroEstacionamento(placa, cliente);
            veiculosNoPatio.put(placa, reg);
            return "Funcionário PUCRS " + pucrs.getNome() + " entrou com o veículo " + placa;
        }

        if (cliente instanceof Tecnopuc tecnopuc) {
            RegistroEstacionamento reg = new RegistroEstacionamento(placa, cliente);
            veiculosNoPatio.put(placa, reg);
            return "Empresa Tecnopuc (" + tecnopuc.getNome() + ") entrou com o veículo " + placa;
        }

        // Default
        RegistroEstacionamento reg = new RegistroEstacionamento(placa, cliente);
        veiculosNoPatio.put(placa, reg);

        return "Entrada registrada para o veículo " + placa + ".";
    }

    // REGISTRA SAÍDA
    public String saida(String placa) {

        placa = placa.toUpperCase();

        RegistroEstacionamento registro = veiculosNoPatio.remove(placa);

        if (registro == null)
            return "Veículo " + placa + " não encontrado no estacionamento!";

        LocalDateTime entrada = registro.getEntrada();
        LocalDateTime saida = LocalDateTime.now(ZoneId.of("America/Sao_Paulo"));
        registro.setSaida(saida);

        // Verifica pernoite
        if (entrada != null && entrada.toLocalDate().isBefore(saida.toLocalDate())) {
            veiculosNoPatio.put(placa, registro);
            return """
                    PERNOITE DETECTADO!
                    O estacionamento NÃO permite pernoite.
                    O veículo deve ser guinchado.
                    """;
        }

        Cliente cliente = registro.getCliente();

        double custo = cliente.calculaCusto(entrada, saida);
        registro.setValorPago(custo); // grava o valor pago no registro

        StringBuilder sb = new StringBuilder();
        if (cliente instanceof Estudante estudante) {
            if (custo > 0) {
                estudante.pagarComCreditos(custo);
                sb.append(String.format(
                        "Estudante %s pagou R$ %.2f. Saldo atual: R$ %.2f%n",
                        estudante.getNome(), custo, estudante.getSaldoCreditos()
                ));
            } else {
                sb.append("Estudante isento (menos de 15 min).\n");
            }
        } else if (cliente instanceof Tecnopuc tecnopuc) {
            if (custo > 0) {
                tecnopuc.acumulaDebito(custo);
                sb.append(String.format(
                        "Empresa %s acumula débito de R$ %.2f (Total: R$ %.2f)%n",
                        tecnopuc.getNome(), custo, tecnopuc.getValorDebito()
                ));
            } else {
                sb.append("Empresa isenta (menos de 15 min).\n");
            }
        } else if (cliente instanceof Pucrs) {
            sb.append("Funcionário PUCRS isento de cobrança.\n");
        }

        sb.append(String.format("Veículo %s saiu às %s.", placa,
                registro.getSaida().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"))));

        return sb.toString();
    }


    // RELATÓRIOS
    public String listarVeiculosNoPatio() {
        if (veiculosNoPatio.isEmpty())
            return "Nenhum veículo no pátio.";

        StringBuilder sb = new StringBuilder("=== VEÍCULOS NO ESTACIONAMENTO ===\n");

        veiculosNoPatio.values().forEach(r ->
                sb.append("Placa: ").append(r.getPlaca())
                        .append(" | Cliente: ").append(r.getCliente().getNome())
                        .append("\n")
        );

        return sb.toString();
    }

    public String relatorioFinanceiro() {
        StringBuilder sb = new StringBuilder("\n=== RELATÓRIO FINANCEIRO ===\n");

        for (Cliente c : clientes.values()) {
            sb.append(
                    switch (c) {
                        case Estudante e ->
                                String.format("Estudante %-10s | Saldo: R$ %.2f%n",
                                        e.getNome(), e.getSaldoCreditos());

                        case Pucrs p ->
                                String.format("PUCRS %-10s | Isento%n",
                                        p.getNome());

                        case Tecnopuc t ->
                                String.format("Tecnopuc %-10s | Débito acumulado: R$ %.2f%n",
                                        t.getNome(), t.getValorDebito());

                        default -> "";
                    }
            );
        }

        return sb.toString();
    }

    


    // CARREGA ESTADO DE ENTRADAS (IMPORTANTE)
    public void carregarEntradas(Map<String, LocalDateTime> entradas, CadastroClientes cadastro) {
        for (Map.Entry<String, LocalDateTime> e : entradas.entrySet()) {

            String placa = e.getKey().toUpperCase();
            LocalDateTime horaEntrada = e.getValue();

            Cliente cliente = cadastro.getPorPlaca(placa);

            if (cliente != null) {

                RegistroEstacionamento registro =
                        new RegistroEstacionamento(cliente, horaEntrada);

                // Necessário porque esse construtor não recebe placa
                registro.setPlaca(placa);

                veiculosNoPatio.put(placa, registro);

            } else {
                System.out.println("Cliente não encontrado para a placa: " + placa);
            }
        }

        System.out.println("Entradas carregadas no estacionamento:");
        veiculosNoPatio.keySet().forEach(p -> System.out.println(" - " + p));
    }


    // GETTERS
    public Map<String, Cliente> getClientes() {
        return clientes;
    }

    public Map<String, RegistroEstacionamento> getVeiculosNoPatio() {
        return veiculosNoPatio;
    }
}

