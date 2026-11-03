package io.mosip.admin.bulkdataupload.batch;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.PlatformTransactionManager;

import io.mosip.admin.TestBootApplication;
import io.mosip.kernel.core.websub.model.EventModel;
import io.mosip.kernel.core.websub.spi.PublisherClient;

/**
 * Launches a job through the same launcher, job repository, transaction manager and listener
 * that bulk upload uses, so a Spring Batch upgrade that no longer matches the BATCH_* schema
 * (tables or sequences) fails here instead of on the first bulk upload.
 * <p>
 * The context configuration is identical to BulkDataUploadControllerTest so that the cached
 * test context is reused and no extra context is started.
 * </p>
 */
@RunWith(SpringRunner.class)
@SpringBootTest(classes = TestBootApplication.class)
@AutoConfigureMockMvc
public class BatchJobLaunchTest {

	@MockitoBean
	private PublisherClient<String, EventModel, HttpHeaders> publisher;

	@Autowired
	@Qualifier("asyncJobLauncher")
	private JobLauncher jobLauncher;

	@Autowired
	private JobRepository jobRepository;

	@Autowired
	private PlatformTransactionManager platformTransactionManager;

	@Autowired
	private JobResultListener jobResultListener;

	@Test
	public void launchJob_withBulkUploadInfrastructure_completes() throws Exception {
		AtomicBoolean stepRan = new AtomicBoolean();
		Job job = new JobBuilder("batchJobLaunchTest", jobRepository)
				.listener(jobResultListener)
				.start(new StepBuilder("batchJobLaunchTestStep", jobRepository)
						.tasklet((contribution, chunkContext) -> {
							stepRan.set(true);
							return RepeatStatus.FINISHED;
						}, platformTransactionManager)
						.build())
				.build();
		JobParameters jobParameters = new JobParametersBuilder()
				.addString("transactionId", "batchJobLaunchTest")
				.addString("username", "batchJobLaunchTest")
				.addLong("time", System.currentTimeMillis())
				.toJobParameters();

		JobExecution execution = jobLauncher.run(job, jobParameters);
		// asyncJobLauncher runs the job on its own thread
		for (int i = 0; i < 200 && execution.isRunning(); i++) {
			Thread.sleep(50);
		}

		assertFalse("job did not finish in time", execution.isRunning());
		assertEquals(execution.getAllFailureExceptions().toString(), BatchStatus.COMPLETED, execution.getStatus());
		assertNotNull(execution.getJobInstance().getId());
		assertTrue(stepRan.get());
	}
}
