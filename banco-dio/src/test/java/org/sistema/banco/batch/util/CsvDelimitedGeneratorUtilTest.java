package org.sistema.banco.batch.util;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CsvDelimitedGeneratorUtilTest {

    @Test
    void rejectsNegativeLineCount() {
        assertThrows(IllegalArgumentException.class,
                () -> CsvDelimitedGeneratorUtil.generateCsvFile("invalid.csv", -1, 0.3));
    }

    @Test
    void rejectsInvalidInactivePercentage() {
        assertThrows(IllegalArgumentException.class,
                () -> CsvDelimitedGeneratorUtil.generateCsvFile("invalid.csv", 10, -0.1));
        assertThrows(IllegalArgumentException.class,
                () -> CsvDelimitedGeneratorUtil.generateCsvFile("invalid.csv", 10, 1.1));
    }

    @Test
    void generatesHeaderAndRequestedNumberOfRows() throws IOException {
        String filename = "test-clientes-contas.csv";
        Path output = Paths.get("src", "main", "resources", "data").resolve(filename);

        try {
            CsvDelimitedGeneratorUtil.generateCsvFile(filename, 3, 0.25);

            assertTrue(Files.isRegularFile(output));
            String content = Files.readString(output, StandardCharsets.UTF_8);
            String[] lines = content.split("\\R");
            assertEquals(4, lines.length);
            assertEquals(
                    "id_cliente,nome_cliente,cpf_cliente,rg_cliente,data_nascimento_cliente,"
                            + "data_atualizacao,ativo,agencia_conta,numero_conta,tipo_conta,saldo_conta",
                    lines[0]
            );
        } finally {
            Files.deleteIfExists(output);
        }
    }
}
