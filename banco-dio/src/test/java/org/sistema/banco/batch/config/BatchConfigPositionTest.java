package org.sistema.banco.batch.config;

import org.junit.jupiter.api.Test;
import org.springframework.batch.core.configuration.annotation.JobBuilderFactory;
import org.springframework.batch.core.configuration.annotation.StepBuilderFactory;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.sistema.banco.batch.model.ClienteContaDTO;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;

class BatchConfigPositionTest {

    @Test
    void createsPositionalReader() {
        BatchConfigPosition config = new BatchConfigPosition(
                mock(JobBuilderFactory.class),
                mock(StepBuilderFactory.class)
        );

        FlatFileItemReader<ClienteContaDTO> reader = config.positionalReader();

        assertNotNull(reader);
    }
}
