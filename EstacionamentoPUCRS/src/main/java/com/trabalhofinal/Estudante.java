package com.trabalhofinal;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit; // Para manipular periodos de tempo
import java.util.Set;

/**
 * Classe para estudantes.
 * Herda de Cliente, sobrescrevendo seus métodos conforme as regras de negócio.
 * -> Algumas regras devem ser implementadas em Estacionamento, e não aqui.
 * 
 * 
 * - Podem registrar até 2 automóveis (placas),
 *   mas apenas um destes pode estar utilizando o estacionamento em um determinado momento
 *   (implementar em Estacionamento)
 * 
 * - Estudantes são cobrados por entrada, independente do tempo de utilização do estacionamento,
 *   o pagamento é feito através de débito no cartão de estudante do aluno (R$ 15,00 reais por entrada).
 * 
 * - Os cartões são carregados em quiosques e a saída nunca é bloqueada.
 * 
 * - Se o estudante estiver devedor até R$ 15,00 reais ele é notificado na entrada seguinte.
 *   A partir deste valor a entrada é recusada e ele pode sair, mas não pode mais entrar.
 */

public class Estudante extends Cliente {
    private double saldoCreditos;

    public Estudante(String cpf, String nome, String celular, double saldoInicial) {
        super(cpf, nome, celular, "ESTUDANTE"); 
        this.saldoCreditos = saldoInicial;
    }

    public double getSaldoCreditos() {
        return saldoCreditos;
    }

    // Valores válidos de carregamento: 15, 50, 100 e 150 reais
    public boolean adicionaCreditos(double creditos) {
        if (creditos == 15.0 || creditos == 50.0 || creditos == 100.0 || creditos == 150.0) {
            this.saldoCreditos += creditos;
            return true;
        }
        return false;
    }

    // Para pagamento, deve ser usado em Estacionamento
    public void pagarComCreditos(double valor) {
        this.saldoCreditos -= valor;
    }

    // Podem registrar até 2 automóveis (placas)
    @Override
    public boolean cadastraVeiculo(String placa) {
        Set<String> veiculos = getVeiculos();
        if (veiculos.size() < 2 && !veiculos.contains(placa)) {
            veiculos.add(placa);
            return true;
        }
        return false;
    }

    // Calcula o custo conforme horário de entrada e saída do estudante + tolerância
    @Override
    public double calculaCusto(LocalDateTime entrada, LocalDateTime saida) {
        long minutos = ChronoUnit.MINUTES.between(entrada, saida);
        if (minutos < 15) return 0.0; // tolerância
        return 15.0; // tarifa fixa por entrada
    }
}