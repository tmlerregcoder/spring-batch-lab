package org.sistema.banco.batch;

import lombok.AllArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionException;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.BeansException;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;

@Log4j2
@SpringBootApplication
@EnableBatchProcessing
@AllArgsConstructor
public class ProjetoBancoBatchApplication implements CommandLineRunner {

    private final JobLauncher jobLauncher;
    private final ApplicationContext applicationContext;

    public static void main(String[] args) {
        SpringApplication.run(ProjetoBancoBatchApplication.class, args);
    }

    @Override
    public void run(String... args) {
        if (args.length == 0) {
            log.info("Nenhum parâmetro fornecido. Informe qual job executar. Ex: java -jar seu-aplicativo.jar nomeDoSeuJob");
            return;
        }
        String jobName = args[0];
        try {
            Job job = applicationContext.getBean(jobName, Job.class);
            log.info("Executando o job: {}", jobName);
            JobParameters parameters = new JobParametersBuilder()
                    .addLong("time", System.currentTimeMillis())
                    .toJobParameters();
            JobExecution jobExecution = jobLauncher.run(job, parameters);

            if (log.isInfoEnabled()) {
                log.info("JobExecution: {}", jobExecution.getStatus());
            }
            if (log.isInfoEnabled()) {
                log.info("Job finalizado com status: {}", jobExecution.getStatus());
            }
        } catch (BeansException | JobExecutionException exception) {
            throw new IllegalStateException("Erro ao executar o job: " + jobName, exception);
        }
    }
}