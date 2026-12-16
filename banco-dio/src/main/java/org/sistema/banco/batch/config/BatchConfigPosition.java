package org.sistema.banco.batch.config;

import org.sistema.banco.batch.converter.StringToLocalDateTimeConverter;
import org.sistema.banco.batch.converter.StringToLocaleDateConverter;
import org.sistema.banco.batch.model.Cliente;
import org.sistema.banco.batch.model.ClienteContaDTO;
import org.sistema.banco.batch.processor.ClienteContaProcessor;
import org.sistema.banco.batch.writer.ClienteWriterComRepository;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.JobBuilderFactory;
import org.springframework.batch.core.configuration.annotation.StepBuilderFactory;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.item.file.mapping.BeanWrapperFieldSetMapper;
import org.springframework.batch.item.file.mapping.FieldSetMapper;
import org.springframework.batch.item.file.transform.Range;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.support.DefaultConversionService;
import org.springframework.core.io.ClassPathResource;

@Configuration
public class BatchConfigPosition {

    private final JobBuilderFactory jobBuilderFactory;
    private final StepBuilderFactory stepBuilderFactory;

    public BatchConfigPosition(JobBuilderFactory jobBuilderFactory, StepBuilderFactory stepBuilderFactory) {
        this.jobBuilderFactory = jobBuilderFactory;
        this.stepBuilderFactory = stepBuilderFactory;
    }

    @Bean
    public FlatFileItemReader<ClienteContaDTO> positionalReader() {
        return new FlatFileItemReaderBuilder<ClienteContaDTO>()
                .name("clienteContaPositionalItemReader")
                .resource(new ClassPathResource("data/clientes_contas_fixed.csv"))
                .fixedLength()
                .columns(
                        new Range(1, 10),
                        new Range(11, 60),
                        new Range(61, 75),
                        new Range(76, 90),
                        new Range(91, 100),
                        new Range(101, 120),
                        new Range(121, 125),
                        new Range(126, 130),
                        new Range(131, 140),
                        new Range(141, 160),
                        new Range(161, 175)
                )
                .names("idCliente", "nomeCliente", "cpfCliente", "rgCliente", "dataNascimentoCliente",
                        "dataAtualizacao", "ativo",
                        "agenciaConta", "numeroConta", "tipoConta", "saldoConta")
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
    public Step importClientesContasPositionalStep(FlatFileItemReader<ClienteContaDTO> positionalReader,
                                                   ClienteContaProcessor processor,
                                                   ClienteWriterComRepository writer) {
        return stepBuilderFactory.get("importClientesContasPositionalStep")
                .<ClienteContaDTO, Cliente>chunk(500)
                .reader(positionalReader)
                .processor(processor)
                .writer(writer)
                .build();
    }

    @Bean
    public Job importUserPositionalJob(Step importClientesContasPositionalStep) {
        return jobBuilderFactory.get("importUserPositionalJob")
                .flow(importClientesContasPositionalStep)
                .end()
                .build();
    }
}