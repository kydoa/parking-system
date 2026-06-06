package com.trabalhofinal;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class RelatorioEstacionamento {

    private CadastroClientes cadastro;
    private Map<String, RegistroEstacionamento> registros;  // todosRegistros da tua view

    public RelatorioEstacionamento(CadastroClientes cadastro,
                                   Map<String, RegistroEstacionamento> registros) {
        this.cadastro = cadastro;
        this.registros = registros;
    }


    // -------------------------------------------------------------
    // 1) Número total de entradas por tipo de usuário no intervalo
    // -------------------------------------------------------------
    public Map<String, Long> entradasPorTipo(LocalDate inicio, LocalDate fim) {
        return registros.values().stream()
                .filter(r -> r.getEntrada() != null)
                .filter(r -> {
                    LocalDate data = r.getEntrada().toLocalDate();
                    return (!data.isBefore(inicio) && !data.isAfter(fim));
                })
                .collect(Collectors.groupingBy(
                        r -> r.getCliente().getTipo(),
                        Collectors.counting()
                ));
    }


    // -------------------------------------------------------------
    // 2) Receita total em um determinado mês/ano
    // -------------------------------------------------------------
    public double receitaMensal(int ano, Month mes) {
        return registros.values().stream()
                .filter(r -> r.getEntrada() != null && r.getSaida() != null)
                .filter(r -> r.getSaida().getMonth() == mes && r.getSaida().getYear() == ano)
                .mapToDouble(RegistroEstacionamento::getValorPagar)
                .sum();
    }


    // -------------------------------------------------------------
    // 3) Relatório de uso por usuário (intervalo de datas)
    // -------------------------------------------------------------
    public List<RegistroEstacionamento> registrosPorUsuario(String cpf,
                                                            LocalDate inicio,
                                                            LocalDate fim) {

        return registros.values().stream()
                .filter(r -> r.getCliente().getCpf().equals(cpf))
                .filter(r -> {
                    LocalDateTime entrada = r.getEntrada();
                    if (entrada == null) return false;
                    LocalDate data = entrada.toLocalDate();
                    return (!data.isBefore(inicio) && !data.isAfter(fim));
                })
                .collect(Collectors.toList());
    }


    // -------------------------------------------------------------
    // 4) Consulta extra usando streams: tempo médio de permanência
    // -------------------------------------------------------------
    public double tempoMedioDePermanenciaHoras() {
        return registros.values().stream()
                .filter(r -> r.getEntrada() != null && r.getSaida() != null)
                .mapToDouble(r ->
                        java.time.Duration.between(r.getEntrada(), r.getSaida()).toMinutes() / 60.0
                )
                .average()
                .orElse(0);
    }


    // -------------------------------------------------------------
    // 5) Consulta extra: total de entradas por dia
    // -------------------------------------------------------------
    public Map<LocalDate, Long> entradasPorDia() {
        return registros.values().stream()
                .filter(r -> r.getEntrada() != null)
                .collect(Collectors.groupingBy(
                        r -> r.getEntrada().toLocalDate(),
                        Collectors.counting()
                ));
    }
}


