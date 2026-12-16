package org.sistema.banco.batch.writer;

import org.junit.jupiter.api.Test;
import org.sistema.banco.batch.model.Cliente;
import org.sistema.banco.batch.repository.ClienteRepository;

import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class ClienteWriterComRepositoryTest {

    @Test
    void writesClientsThroughRepository() {
        ClienteRepository repository = mock(ClienteRepository.class);
        ClienteWriterComRepository writer = new ClienteWriterComRepository(repository);
        List<Cliente> clients = List.of(new Cliente());

        writer.write(clients);

        verify(repository).saveAll(clients);
    }
}
