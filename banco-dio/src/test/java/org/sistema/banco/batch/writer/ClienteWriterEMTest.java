package org.sistema.banco.batch.writer;

import org.junit.jupiter.api.Test;
import org.sistema.banco.batch.model.Cliente;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ClienteWriterEMTest {

    @Test
    void configuresWriterToPersistClients() {
        EntityManagerFactory factory = mock(EntityManagerFactory.class);
        ClienteWriterEM writer = new ClienteWriterEM();
        writer.configure(factory);

        org.junit.jupiter.api.Assertions.assertDoesNotThrow(writer::afterPropertiesSet);
    }

    @Test
    void delegatesItemPersistenceToEntityManager() {
        EntityManagerFactory factory = mock(EntityManagerFactory.class);
        EntityManager entityManager = mock(EntityManager.class);
        Cliente cliente = new Cliente();
        when(entityManager.contains(cliente)).thenReturn(false);
        TestJpaWriter writer = new TestJpaWriter(factory);

        writer.writeEntities(entityManager, List.of(cliente));

        verify(entityManager).persist(cliente);
    }

    private static final class TestJpaWriter extends ClienteWriterEM {
        private TestJpaWriter(EntityManagerFactory factory) {
            configure(factory);
        }

        private void writeEntities(EntityManager entityManager, List<? extends Cliente> items) {
            doWrite(entityManager, items);
        }
    }
}
