package com.trabalhofinal;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/* Classe implementada a partir das dicas do professor para leitura dos arquivos.
 * Por enquanto, não têm muitos dados lá, mas já foi testado o carregamento
 * dos dados a partir do arquivo na main, e funciona.
*/

public class LeitorArquivos {
    
    public static List<Cliente> carregaClientesLista(String nomeArquivo, CadastroClientes cadastro) {
        List<Cliente> clientes = new LinkedList<>();
        try {
        java.nio.file.Files.lines(java.nio.file.Paths.get(nomeArquivo))
            .filter(linha -> !linha.trim().isEmpty())
            .forEach(linha -> {
            String[] partes = linha.split(",");
            String cpf = partes[0];
            String nome = partes[1];
            String celular = partes[2];
            Cliente cliente;

        if (partes[4].equals("Estudante")) {
            double credito = Double.parseDouble(partes[3]);
            cliente = new Estudante(cpf, nome, celular, credito);
        for (int i = 5; i < partes.length; i++) {
            cliente.cadastraVeiculo(partes[i]);
        }
        } else if (partes[4].equals("Tecnopuc")) {
            double debito = Double.parseDouble(partes[3]);
            cliente = new Tecnopuc(cpf, nome, celular, debito);
            for (int i = 5; i < partes.length; i++) {
                cliente.cadastraVeiculo(partes[i]);
            }
        } else if (partes[3].equals("Pucrs")) {
            cliente = new Pucrs(cpf, nome, celular);
            for (int i = 4; i < partes.length; i++) {
                cliente.cadastraVeiculo(partes[i]);
            }
        } else {
            throw new IllegalArgumentException("Tipo de cliente desconhecido: " + partes[4]);
        }
            clientes.add(cliente);
            cadastro.cadastrarCliente(cliente); // Pra cadastrar em CadastroClientes
        });
        } catch (java.io.IOException | IllegalArgumentException e) {
            throw new RuntimeException("Erro ao ler arquivo de clientes: " +
            e.getMessage(), e);
            }
        return clientes;
    }

    public static Map<String, LocalDateTime> carregaDeEntradasMap(String nomeArquivo) {
        Map<String,LocalDateTime> entradas = new HashMap<>();
        try {
            java.nio.file.Files.lines(java.nio.file.Paths.get(nomeArquivo))
                .filter(linha -> !linha.trim().isEmpty())
                .forEach(linha -> {
                    String[] partes = linha.split(",");
                    String placa = partes[0];
                    String data = partes[1];
                    String hora = partes[2];
                    // Combina data e hora e converte para LocalDateTime
                    String dataHora = data + " " + hora;
                    DateTimeFormatter formatter =
                        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
                    LocalDateTime horarioEntrada =
                        LocalDateTime.parse(dataHora, formatter);
                    // Registra a entrada no estacionamento
                    entradas.put(placa, horarioEntrada);
                });
            } catch (java.io.IOException e) {
                throw new RuntimeException("Erro ao ler arquivo de entradas: " + e.getMessage(), e);
            }
            return entradas;
        }

    public static void escreverClientesLista(String nomeArquivo, CadastroClientes cadastro) {
        List<String> linhas = new LinkedList<>();
        
        for (Cliente cliente : cadastro.getTodosClientes()) {
            StringBuilder linha = new StringBuilder();
            
            linha.append(cliente.getCpf()).append(",");
            linha.append(cliente.getNome()).append(",");
            linha.append(cliente.getCelular());
            
            String tipo = cliente.getTipo();
            
            if (tipo.equals("ESTUDANTE")) {
                linha.append(",").append(((Estudante) cliente).getSaldoCreditos()).append(",").append("Estudante"); 
            } else if (tipo.equals("TECNOPUC")) {
                linha.append(",").append(((Tecnopuc) cliente).getValorDebito()).append(",").append("Tecnopuc");
            } else {
                linha.append(",").append("Pucrs"); 
            }
            
            for (String placa : cliente.getVeiculos()) {
                linha.append(",").append(placa);
            }
            
            linhas.add(linha.toString());
        }

        try {
            // Reescreve o arquivo inteiro, garantindo que as alterações nas placas sejam salvas.
            Files.write(Paths.get(nomeArquivo), linhas);
        } catch (java.io.IOException e) {
            System.err.println("Erro ao salvar clientes: " + e.getMessage());
        }
    }
}
