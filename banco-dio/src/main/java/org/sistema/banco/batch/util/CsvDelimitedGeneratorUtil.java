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

public final class CsvDelimitedGeneratorUtil {

    private static final Logger LOGGER = Logger.getLogger(CsvDelimitedGeneratorUtil.class.getName());
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final Random RANDOM = new Random();

    private CsvDelimitedGeneratorUtil() {
    }

    public static void generateCsvFile(String filename, int numLines, double inactivePercentage) {
        validateArguments(numLines, inactivePercentage);

        Path resourcesPath = Paths.get("src", "main", "resources", "data");
        createDirectory(resourcesPath);
        Path outputPath = resourcesPath.resolve(filename);
        String[] headers = {
                "id_cliente", "nome_cliente", "cpf_cliente", "rg_cliente", "data_nascimento_cliente",
                "data_atualizacao", "ativo",
                "agencia_conta", "numero_conta", "tipo_conta", "saldo_conta"
        };

        LOGGER.info(() -> "--- Gerando arquivo CSV com Java: '" + outputPath + "' com " + numLines + " linhas ---");

        try (BufferedWriter writer = Files.newBufferedWriter(outputPath, StandardCharsets.UTF_8)) {
            writer.write(String.join(",", headers));
            writer.newLine();

            ClientData[] clientCache = generateClientCache(numLines, inactivePercentage);
            writeClientRows(writer, clientCache, numLines);
            LOGGER.info(() -> "Arquivo '" + filename + "' com " + numLines + " linhas gerado com sucesso!");
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível gerar o arquivo CSV " + outputPath, e);
        }
    }

    private static void validateArguments(int numLines, double inactivePercentage) {
        if (numLines < 0) {
            throw new IllegalArgumentException("O número de linhas não pode ser negativo.");
        }
        if (inactivePercentage < 0 || inactivePercentage > 1) {
            throw new IllegalArgumentException("A proporção de inativos deve estar entre 0 e 1.");
        }
    }

    private static void createDirectory(Path resourcesPath) {
        try {
            Files.createDirectories(resourcesPath);
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível criar o diretório " + resourcesPath, e);
        }
    }

    private static ClientData[] generateClientCache(int numLines, double inactivePercentage) {
        int numUniqueClients = Math.max(1, numLines / 2);
        ClientData[] clientCache = new ClientData[numUniqueClients];
        for (int i = 0; i < numUniqueClients; i++) {
            clientCache[i] = generateSingleClientData(i + 1, inactivePercentage);
        }
        return clientCache;
    }

    private static void writeClientRows(BufferedWriter writer, ClientData[] clientCache, int numLines)
            throws IOException {
        int numUniqueClients = clientCache.length;
        String[] accountTypes = {"Corrente", "Poupanca", "Investimento"};

        for (int i = 0; i < numLines; i++) {
            ClientData clientInfo = clientCache[RANDOM.nextInt(numUniqueClients)];
            String[] row = clientInfo.toRow(accountTypes);
            writer.write(String.join(",", row));
            writer.newLine();

            if ((i + 1) % 50000 == 0) {
                int generatedLines = i + 1;
                LOGGER.info(() -> "Geradas " + generatedLines + " linhas...");
            }
        }
    }

    private static ClientData generateSingleClientData(long id, double inactivePercentage) {
        String name = "Cliente Java " + id;
        String cpf = generateCpf();
        String rg = generateRg();
        LocalDate dob = LocalDate.of(1950 + RANDOM.nextInt(51), RANDOM.nextInt(12) + 1, RANDOM.nextInt(28) + 1);
        LocalDateTime updateDate = LocalDateTime.now().minusDays(RANDOM.nextInt(366));
        boolean active = RANDOM.nextDouble() > inactivePercentage;

        return new ClientData(id, name, cpf, rg, dob, updateDate, active);
    }

    private static String generateCpf() {
        StringBuilder cpf = new StringBuilder();
        for (int i = 0; i < 11; i++) {
            cpf.append(RANDOM.nextInt(10));
        }
        return cpf.toString();
    }

    private static String generateRg() {
        StringBuilder rg = new StringBuilder();
        for (int i = 0; i < 9; i++) {
            rg.append(RANDOM.nextInt(10));
        }
        return rg.toString();
    }

    private record ClientData(long id, String nome, String cpf, String rg,
                              LocalDate dataNascimento, LocalDateTime dataAtualizacao, boolean ativo) {
        private String[] toRow(String... accountTypes) {
            String agencia = String.format(Locale.ROOT, "%04d", RANDOM.nextInt(9999) + 1);
            String numeroConta = String.format(Locale.ROOT, "%05d-%d",
                    RANDOM.nextInt(90000) + 10000, RANDOM.nextInt(10));
            String tipoConta = accountTypes[RANDOM.nextInt(accountTypes.length)];
            double saldo = 10.0 + (100000.0 - 10.0) * RANDOM.nextDouble();
            String formattedSaldo = String.format(Locale.US, "%.2f", saldo);

            return new String[]{
                    String.valueOf(id),
                    nome,
                    cpf,
                    rg,
                    dataNascimento.format(DATE_FORMATTER),
                    dataAtualizacao.format(DATETIME_FORMATTER),
                    String.valueOf(ativo),
                    agencia,
                    numeroConta,
                    tipoConta,
                    formattedSaldo
            };
        }
    }

    public static void main(String[] args) {
        generateCsvFile("clientes_contas.csv", 700000, 0.30);
    }
}