package org.sistema.banco.batch.processor;

import org.junit.jupiter.api.Test;
import org.sistema.banco.batch.model.Cliente;
import org.sistema.banco.batch.model.ClienteContaDTO;
import org.sistema.banco.batch.model.Conta;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClienteContaProcessorTest {

    private final ClienteContaProcessor processor = new ClienteContaProcessor();

    @Test
    void processMapsClientAndAccountFields() {
        ClienteContaDTO dto = createDto();

        Cliente cliente = processor.process(dto);

        assertEquals(dto.getIdCliente(), cliente.getIdClienteOrigem());
        assertEquals(dto.getNomeCliente(), cliente.getNome());
        assertEquals(dto.getCpfCliente(), cliente.getCpf());
        assertEquals(dto.getRgCliente(), cliente.getRg());
        assertEquals(dto.getDataNascimentoCliente(), cliente.getDataNascimento());
        assertEquals(dto.getDataAtualizacao(), cliente.getDataAtualizacao());
        assertTrue(cliente.getAtivo());

        assertEquals(1, cliente.getContas().size());
        Conta conta = cliente.getContas().get(0);
        assertEquals(dto.getAgenciaConta(), conta.getAgencia());
        assertEquals(dto.getNumeroConta(), conta.getNumero());
        assertEquals(dto.getTipoConta(), conta.getTipo());
        assertEquals(dto.getSaldoConta(), conta.getSaldo());
        assertSame(cliente, conta.getCliente());
    }

    @Test
    void processUsesDefaultsWhenOptionalValuesAreMissing() {
        ClienteContaDTO dto = new ClienteContaDTO();

        Cliente cliente = processor.process(dto);

        assertFalse(cliente.getAtivo());
        assertNotNull(cliente.getContas());
        assertEquals(1, cliente.getContas().size());
        assertEquals(BigDecimal.ZERO, cliente.getContas().get(0).getSaldo());
    }

    private ClienteContaDTO createDto() {
        ClienteContaDTO dto = new ClienteContaDTO();
        dto.setIdCliente(12L);
        dto.setNomeCliente("Ana Silva");
        dto.setCpfCliente("12345678901");
        dto.setRgCliente("1234567");
        dto.setDataNascimentoCliente(LocalDate.of(1990, 5, 17));
        dto.setDataAtualizacao(LocalDateTime.of(2024, 1, 2, 3, 4, 5));
        dto.setAtivo(true);
        dto.setAgenciaConta("1234");
        dto.setNumeroConta("98765-4");
        dto.setTipoConta("Corrente");
        dto.setSaldoConta(new BigDecimal("125.50"));
        return dto;
    }
}
