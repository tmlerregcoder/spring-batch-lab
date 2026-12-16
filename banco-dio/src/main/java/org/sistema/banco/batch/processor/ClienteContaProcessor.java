package org.sistema.banco.batch.processor;

import org.sistema.banco.batch.model.Cliente;
import org.sistema.banco.batch.model.ClienteContaDTO;
import org.sistema.banco.batch.model.Conta;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

@Component
public class ClienteContaProcessor implements ItemProcessor<ClienteContaDTO, Cliente> {
    @Override
    public Cliente process(ClienteContaDTO item) {
        Cliente cliente = new Cliente();
        cliente.setIdClienteOrigem(item.getIdCliente());
        cliente.setNome(item.getNomeCliente());
        cliente.setCpf(item.getCpfCliente());
        cliente.setRg(item.getRgCliente());
        cliente.setDataNascimento(item.getDataNascimentoCliente());
        cliente.setDataAtualizacao(item.getDataAtualizacao());
        cliente.setAtivo(Boolean.TRUE.equals(item.getAtivo()));

        Conta conta = new Conta();
        conta.setAgencia(item.getAgenciaConta());
        conta.setNumero(item.getNumeroConta());
        conta.setTipo(item.getTipoConta());
        conta.setSaldo(item.getSaldoContaOrZero());
        conta.setCliente(cliente);

        // A lista 'contas' já é inicializada em Cliente.java
        cliente.getContas().add(conta);

        return cliente;
    }
}