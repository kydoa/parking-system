package com.trabalhofinal;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Classe responsável por cadastrar e listar clientes e suas placas.
 * Utilizando Map porque procuramos dados a partir das chaves.
 * Implementada a partir de dicas do professor.
 */

public class CadastroClientes {
    private static  final Map<String, Cliente> mapaClientes = new HashMap<>();

    public void cadastrarCliente(Cliente cliente) {
        // Se cliente com esse CPF ainda não foi cadastrado e não nulos
        if (mapaClientes.containsKey(cliente.getCpf()) == false && cliente.getCpf() != null) {
            mapaClientes.put(cliente.getCpf(), cliente);
        }
    }

     public Cliente getPorCpf(String cpf) {
        return mapaClientes.get(cpf);
    }

    // Procura e retorna cliente a partir de placa de veiculo, 
    // iterando pelo mapa de clientes e procurando pela placa
    public Cliente getPorPlaca(String placa) {
        for (Cliente cliente : mapaClientes.values()) {
            Set<String> veiculosCliente = cliente.getVeiculos();   

            if (veiculosCliente.contains(placa)) {
                return cliente;
            }
        }
        return null;
    }

    public Map<String, Cliente> getMapaClientes() {
        return mapaClientes;
    }

    public Collection<Cliente> getTodosClientes() {
    return mapaClientes.values();
}

}