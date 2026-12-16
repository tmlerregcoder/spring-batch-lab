package org.sistema.banco.batch.util;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Random;
import java.util.logging.Logger;

public final class CsvFixedLengthGenerator {
    private static final Logger LOGGER = Logger.getLogger(CsvFixedLengthGenerator.class.getName());
    private static final int NUM_RECORDS = 700000;
    private static final Path DIRECTORY_PATH = Paths.get("src", "main", "resources", "data");
    private static final Path FILE_PATH = DIRECTORY_PATH.resolve("clientes_contas_fixed.csv");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss ");
    private static final String[] ACCOUNT_TYPES = {"Corrente", "Poupanca", "Investimento"};

    private CsvFixedLengthGenerator() {
    }

    public static void main(String[] args) {
        try {
            Files.createDirectories(DIRECTORY_PATH);
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível criar o diretório " + DIRECTORY_PATH, e);
        }

        Random random = new Random();

        LOGGER.info(() -> "Gerando arquivo CSV de tamanho fixo em: " + FILE_PATH);

        try (BufferedWriter writer = Files.newBufferedWriter(FILE_PATH, StandardCharsets.UTF_8)) {
            writer.write(String.format(Locale.ROOT, "%-10s%-50s%-15s%-15s%-10s%-20s%-5s%-5s%-10s%-20s%-15s",
                    "IDCLIENTE", "NOMECLIENTE", "CPFCLIENTE", "RGCLIENTE", "DTNASCIMENTO",
                    "DTATUALIZACAO", "ATIVO", "AGCONTA", "NUMCONTA", "TIPOCONTA", "SALDOCONTA"));
            writer.newLine();

            for (int i = 1; i <= NUM_RECORDS; i++) {
                String idCliente = String.format(Locale.ROOT, "%010d", i);

                String nomeCliente = String.format(Locale.ROOT, "%-50s", "Cliente Teste " + i);

                String cpfCliente = String.format(Locale.ROOT, "%015d", random.nextLong(1_000_000_000_000_000L));

                String rgCliente = String.format(Locale.ROOT, "%015d", random.nextLong(1_000_000_000_000_000L));

                LocalDate dataNascimento = LocalDate.of(1950 + random.nextInt(50), random.nextInt(12) + 1, random.nextInt(28) + 1);
                String dataNascimentoStr = dataNascimento.format(DATE_FORMATTER);

                LocalDateTime dataAtualizacao = LocalDateTime.now().minusMinutes(random.nextInt(10000)).minusSeconds(random.nextInt(60));
                String dataAtualizacaoStr = dataAtualizacao.format(DATE_TIME_FORMATTER);

                String ativo = random.nextBoolean() ? "true " : "false";

                String agenciaConta = String.format(Locale.ROOT, "%05d", 1000 + random.nextInt(9000));

                String numeroContaRaw = String.format(Locale.ROOT, "%d-%d",
                        random.nextInt(999999999) + 1, random.nextInt(10));
                String numeroConta = String.format(Locale.ROOT, "%-10s", numeroContaRaw).substring(0, 10);

                String tipoConta = String.format(Locale.ROOT, "%-20s",
                        ACCOUNT_TYPES[random.nextInt(ACCOUNT_TYPES.length)]);

                double saldo = 100.00 + random.nextDouble() * 9999999.99;
                String saldoConta = String.format(Locale.ROOT, "%015.2f", saldo);

                writer.write(
                        idCliente +
                                nomeCliente +
                                cpfCliente +
                                rgCliente +
                                dataNascimentoStr +
                                dataAtualizacaoStr +
                                ativo +
                                agenciaConta +
                                numeroConta +
                                tipoConta +
                                saldoConta
                );
                writer.newLine();
            }
            LOGGER.info(() -> "Arquivo CSV gerado com sucesso: " + NUM_RECORDS + " linhas.");

        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível gerar o arquivo CSV " + FILE_PATH, e);
        }
    }
}