package org.sistema.banco.batch.processor;

import org.sistema.banco.batch.model.Cliente;
import org.sistema.banco.batch.model.ClienteContaDTO;
import org.sistema.banco.batch.model.Conta;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Optional;

@Component
public class ClienteContaProcessor implements ItemProcessor<ClienteContaDTO, Cliente> {
    @Override
    public Cliente process(ClienteContaDTO item) throws Exception {
        Cliente cliente = new Cliente();
        cliente.setIdClienteOrigem(item.getIdCliente());
        cliente.setNome(item.getNomeCliente());
        cliente.setCpf(item.getCpfCliente());
        cliente.setRg(item.getRgCliente());
        cliente.setDataNascimento(item.getDataNascimentoCliente());
        cliente.setDataAtualizacao(item.getDataAtualizacao());
        cliente.setAtivo(Optional.ofNullable(item.getAtivo()).orElse(false));

        Conta conta = new Conta();
        conta.setAgencia(item.getAgenciaConta());
        conta.setNumero(item.getNumeroConta());
        conta.setTipo(item.getTipoConta());
        conta.setSaldo(Optional.ofNullable(item.getSaldoConta()).orElse(BigDecimal.ZERO));
        conta.setCliente(cliente);

        // A lista 'contas' já é inicializada em Cliente.java
        cliente.getContas().add(conta);

        return cliente;
    }
}