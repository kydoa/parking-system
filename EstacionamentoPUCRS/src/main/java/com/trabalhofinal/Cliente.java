package com.trabalhofinal;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Classe Cliente é classe abstrata. Estudante, Pucrs e Tecnopuc herdam
 * e sobrescrevem 2 métodos dela (polimorfismo).
 * Inspirada na classe que o professor criou e nas dicas que ele postou.
 */

public abstract class Cliente {
    private final String cpf;
    private final String nome;
    private final String celular;
    private final Set<String> veiculos;
    private final String tipo;
    // Veiculos registrados no nome do cliente, nao permite elementos repetidos

    public Cliente(String cpf, String nome, String celular, String tipo) {
        this.cpf = cpf;
        this.nome = nome;
        this.celular = celular;
        this.veiculos = new HashSet<>();
        this.tipo = tipo;
    }

    // Métodos abstratos (devem ser sobrescritos nas classes que herdarem desta):
    public abstract boolean cadastraVeiculo(String placa);
    public abstract double calculaCusto(LocalDateTime entrada, LocalDateTime saida);

    // Getters
    public String getCpf() { return cpf; }
    public String getNome() { return nome; }
    public String getCelular() { return celular; }
    public String getTipo() {return tipo;}
    public Set<String> getVeiculos() { return veiculos; }
}
