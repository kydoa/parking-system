package com.trabalhofinal;

import java.time.LocalDateTime;

public class RegistroEstacionamento {
    private String placa;
    private LocalDateTime entrada;
    private LocalDateTime saida;
    private final Cliente cliente;
    private double valorPago; 

    public RegistroEstacionamento(Cliente cliente, LocalDateTime entrada) {
    this.cliente = cliente;
    this.entrada = entrada;

    // Placa padrão: primeira placa do cliente
    if (!cliente.getVeiculos().isEmpty()) {
        this.placa = cliente.getVeiculos().iterator().next();
    }
}


    public RegistroEstacionamento(String placa, Cliente cliente) {
        this.placa = placa.toUpperCase();
        this.cliente = cliente;
        this.entrada = LocalDateTime.now();
    }

    public void registrarSaida() {
        this.saida = LocalDateTime.now();
    }

    public LocalDateTime getEntrada() {
        return entrada;
    }

    public LocalDateTime getSaida() {
        return saida;
    }

    public String getPlaca() {
        if (cliente == null || cliente.getVeiculos().isEmpty()) {
            return "-";
        }
        return String.join(", ", cliente.getVeiculos());
    }


    public Cliente getCliente() {
        return cliente;
    }

    public void setSaida(LocalDateTime saida) {
        this.saida = saida;
    }

    public void setEntrada(LocalDateTime entrada) {
        this.entrada = entrada;
    }

    public void setPlaca(String placa) {
        this.placa = placa.toUpperCase();
    }

    
    public double getValorPagar() {
        return valorPago; // sempre retorna o valor pago registrado na saída
    }

    public double getValorPago() {
        return valorPago;
    }

    public void setValorPago(double valorPago) {
        this.valorPago = valorPago;
    }


    @Override
    public String toString() {
        return String.format("Placa: %s | Cliente: %s | Entrada: %s | Saída: %s",
                placa != null ? placa : "(sem placa)",
                cliente != null ? cliente.getNome() : "(sem cliente)",
                entrada != null ? entrada : "(sem entrada)",
                saida != null ? saida : "(sem saída)");
    }
}
