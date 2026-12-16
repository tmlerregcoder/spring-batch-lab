package org.sistema.banco.batch.config;

import org.sistema.banco.batch.converter.StringToLocalDateTimeConverter;
import org.sistema.banco.batch.converter.StringToLocaleDateConverter;
import org.sistema.banco.batch.model.Cliente;
import org.sistema.banco.batch.model.ClienteContaDTO;
import org.sistema.banco.batch.processor.ClienteContaProcessor;
import org.sistema.banco.batch.writer.ClienteWriterEM;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.JobBuilderFactory;
import org.springframework.batch.core.configuration.annotation.StepBuilderFactory;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.item.file.mapping.BeanWrapperFieldSetMapper;
import org.springframework.batch.item.file.mapping.FieldSetMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.support.DefaultConversionService;
import org.springframework.core.io.ClassPathResource;

import javax.persistence.EntityManagerFactory;

@Configuration
public class BatchConfig {
    private final JobBuilderFactory jobBuilderFactory;
    private final StepBuilderFactory stepBuilderFactory;
    private final EntityManagerFactory entityManagerFactory;

    public BatchConfig(JobBuilderFactory jobBuilderFactory, StepBuilderFactory stepBuilderFactory,
                       EntityManagerFactory entityManagerFactory) {
        this.jobBuilderFactory = jobBuilderFactory;
        this.stepBuilderFactory = stepBuilderFactory;
        this.entityManagerFactory = entityManagerFactory;
    }

    @Bean
    public FlatFileItemReader<ClienteContaDTO> reader() {
        return new FlatFileItemReaderBuilder<ClienteContaDTO>()
                .name("clienteContaItemReader")
                .resource(new ClassPathResource("data/clientes_contas.csv"))
                .delimited()
                .names(
                        "idCliente", "nomeCliente", "cpfCliente", "rgCliente", "dataNascimentoCliente",
                        "dataAtualizacao", "ativo",
                        "agenciaConta", "numeroConta", "tipoConta", "saldoConta"
                )
                .fieldSetMapper(clienteContaFieldSetMapper())
                .linesToSkip(1)
                .build();
    }

    private FieldSetMapper<ClienteContaDTO> clienteContaFieldSetMapper() {
        BeanWrapperFieldSetMapper<ClienteContaDTO> mapper = new BeanWrapperFieldSetMapper<>();
        mapper.setTargetType(ClienteContaDTO.class);

        DefaultConversionService conversionService = new DefaultConversionService();
        conversionService.addConverter(new StringToLocaleDateConverter());
        conversionService.addConverter(new StringToLocalDateTimeConverter());
        mapper.setConversionService(conversionService);
        return mapper;
    }

    @Bean
    public ClienteWriterEM writer() {
        ClienteWriterEM writer = new ClienteWriterEM();
        writer.configure(entityManagerFactory);
        return writer;
    }

    @Bean
    public Step importClientesContasStep(FlatFileItemReader<ClienteContaDTO> reader,
                                         ClienteContaProcessor processor,
                                         ClienteWriterEM writer) {
        return stepBuilderFactory.get("importClientesContasStep")
                .<ClienteContaDTO, Cliente>chunk(500)
                .reader(reader)
                .processor(processor)
                .writer(writer)
                .build();
    }

    @Bean
    public Job importUserJob(Step importClientesContasStep) {
        return jobBuilderFactory.get("importUserJob")
                .flow(importClientesContasStep)
                .end()
                .build();
    }
}