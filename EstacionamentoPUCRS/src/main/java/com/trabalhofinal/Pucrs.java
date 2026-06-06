package com.trabalhofinal;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * Classe para funcionários PUCRS (professores e técnicos administrativos).
 * Herda de Cliente, sobrescrevendo seus métodos conforme as regras de negócio.
 * 
 * Implementar na classe Estacionamento: só pode estacionar um carro de cada vez
 */

public class Pucrs extends Cliente {

    public Pucrs(String cpf, String nome, String celular) {
        super(cpf, nome, celular,"PUCRS"); 
    }

    // Funcionários PUCRS podem registrar até 2 automóveis (placas)
    // Esse método só cadastra veículo se ainda há espaço no Set e se não é placa repetida.
    @Override
    public boolean cadastraVeiculo(String placa) {
        Set<String> veiculos = getVeiculos();
        if (veiculos.size() < 2 && !veiculos.contains(placa)) {
            veiculos.add(placa);
            return true;
        }
        return false;
    }

    // Funcionários PUCRS não pagam estacionamento
    @Override
    public double calculaCusto(LocalDateTime entrada, LocalDateTime saida) {
        return 0.0; // isento
    }
}
