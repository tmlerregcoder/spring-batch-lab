package org.sistema.banco.batch.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClienteContaDTO {
    private Long idCliente;
    private String nomeCliente;
    private String cpfCliente;
    private String rgCliente;
    private LocalDate dataNascimentoCliente;
    private LocalDateTime dataAtualizacao;
    private Boolean ativo;

    private String agenciaConta;
    private String numeroConta;
    private String tipoConta;
    private BigDecimal saldoConta;

    public BigDecimal getSaldoContaOrZero() {
        return saldoConta == null ? BigDecimal.ZERO : saldoConta;
    }
}