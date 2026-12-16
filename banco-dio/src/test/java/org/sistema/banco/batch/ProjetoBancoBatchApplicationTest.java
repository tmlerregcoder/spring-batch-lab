package org.sistema.banco.batch;

import org.junit.jupiter.api.Test;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProjetoBancoBatchApplicationTest {

    @Test
    void doesNothingWhenNoJobNameIsProvided() throws Exception {
        JobLauncher launcher = mock(JobLauncher.class);
        ApplicationContext context = mock(ApplicationContext.class);
        ProjetoBancoBatchApplication application = new ProjetoBancoBatchApplication(launcher, context);

        application.run();

        verify(context, never()).getBean(any(String.class), eq(Job.class));
        verify(launcher, never()).run(any(Job.class), any(JobParameters.class));
    }

    @Test
    void resolvesAndRunsTheRequestedJob() throws Exception {
        JobLauncher launcher = mock(JobLauncher.class);
        ApplicationContext context = mock(ApplicationContext.class);
        Job job = mock(Job.class);
        JobExecution execution = mock(JobExecution.class);
        when(context.getBean("importUserJob", Job.class)).thenReturn(job);
        when(launcher.run(eq(job), any(JobParameters.class))).thenReturn(execution);
        when(execution.isRunning()).thenReturn(false);
        when(execution.getStatus()).thenReturn(BatchStatus.COMPLETED);
        ProjetoBancoBatchApplication application = new ProjetoBancoBatchApplication(launcher, context);

        application.run("importUserJob");

        verify(context).getBean("importUserJob", Job.class);
        verify(launcher).run(eq(job), any(JobParameters.class));
    }

    @Test
    void wrapsUnknownJobResolutionFailure() {
        JobLauncher launcher = mock(JobLauncher.class);
        ApplicationContext context = mock(ApplicationContext.class);
        when(context.getBean("missingJob", Job.class)).thenThrow(new BeansException("missing") {});
        ProjetoBancoBatchApplication application = new ProjetoBancoBatchApplication(launcher, context);

        assertThrows(IllegalStateException.class, () -> application.run("missingJob"));
    }
}
