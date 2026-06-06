package com.trabalhofinal;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit; // Para manipular periodos de tempo
import java.util.Set;

/**
 * Classe para funcionários do Tecnopuc.
 * Herda de Cliente, sobrescrevendo seus métodos conforme as regras de negócio.
 * -> Algumas regras devem ser implementadas em Estacionamento, e não aqui.

 * - Estes usuários são empresas que cadastram um número qualquer
 *   de automóveis (placas) dos seus funcionários
 * - Não há restrição na entrada.
 * - A empresa realiza um pagamento mensal a partir do valor de R$ 1,50 reais
 *   para cada hora de uso do estacionamento dos seus funcionários.
*/

public class Tecnopuc extends Cliente {
    private double valorDebito;

    public Tecnopuc(String cpf, String nome, String celular, double valorInicial) {
        super(cpf, nome, celular,"TECNOPUC"); 
        this.valorDebito = valorInicial;
    }

    public double getValorDebito() {
        return valorDebito;
    }

    // Pagamento mensal da empresa (acúmulo de débito - usar em Estacionamento)
    public boolean acumulaDebito(double valor) {
        this.valorDebito += valor;
        return true;
    }

    // Podem ser cadastrados quantos veículos quiser
    @Override
    public boolean cadastraVeiculo(String placa) {
        Set<String> veiculos = getVeiculos();
        if (!veiculos.contains(placa)) {
            veiculos.add(placa);
            return true;
        }
        return false;
    }

    // 1,50 por hora
    @Override
    public double calculaCusto(LocalDateTime entrada, LocalDateTime saida) {
        long minutos = ChronoUnit.MINUTES.between(entrada, saida);
        if (minutos < 15) return 0.0; // tolerância
        long horas = (long) Math.ceil(minutos / 60.0); // Divide em hora e arredonda hora pra cima
        return horas * 1.50;
    }
}