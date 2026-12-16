package org.sistema.banco.batch.writer;

import org.sistema.banco.batch.model.Cliente;
import org.springframework.batch.item.database.JpaItemWriter;

import javax.persistence.EntityManagerFactory;

public class ClienteWriterEM extends JpaItemWriter<Cliente> {

    public void configure(EntityManagerFactory entityManagerFactory) {
        setEntityManagerFactory(entityManagerFactory);
        setUsePersist(true);
    }
}