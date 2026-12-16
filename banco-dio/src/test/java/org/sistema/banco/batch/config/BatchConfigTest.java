package org.sistema.banco.batch.config;

import org.junit.jupiter.api.Test;
import org.springframework.batch.core.configuration.annotation.JobBuilderFactory;
import org.springframework.batch.core.configuration.annotation.StepBuilderFactory;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.sistema.banco.batch.model.ClienteContaDTO;

import javax.persistence.EntityManagerFactory;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;

class BatchConfigTest {

    @Test
    void createsDelimitedReader() {
        BatchConfig config = new BatchConfig(
                mock(JobBuilderFactory.class),
                mock(StepBuilderFactory.class),
                mock(EntityManagerFactory.class)
        );

        FlatFileItemReader<ClienteContaDTO> reader = config.reader();

        assertNotNull(reader);
    }

    @Test
    void createsWriterWithEntityManagerFactory() {
        EntityManagerFactory entityManagerFactory = mock(EntityManagerFactory.class);
        BatchConfig config = new BatchConfig(
                mock(JobBuilderFactory.class),
                mock(StepBuilderFactory.class),
                entityManagerFactory
        );

        assertNotNull(config.writer());
    }
}
