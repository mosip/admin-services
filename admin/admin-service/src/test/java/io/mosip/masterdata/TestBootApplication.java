package io.mosip.masterdata;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceTransactionManagerAutoConfiguration;
import org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;

import io.mosip.mergedadmin.config.LocalDateLocalTimeConfig;
import io.mosip.mergedadmin.httpfilter.HttpFilterConfig;
import io.mosip.masterdata.config.MasterDataSourceConfig;
import io.mosip.mergedadmin.web.UnmappedPathExceptionHandler;
import io.mosip.admin.packetstatusupdater.util.RestClient;
import io.mosip.masterdata.config.TestConfig;
import io.mosip.masterdata.config.TestSecurityConfig;

/**
 * Main class of Sync handler Application.
 *
 * @author Abhishek Kumar
 * @since 1.0.0
 */

// Mirrors AdminBootApplication's single-datasource setup: MasterDataSourceConfig is the only
// dataSource/entityManagerFactory, so kernel's HibernateDaoConfig is no longer imported and
// datasource auto-configuration is excluded. RestClient lives in io.mosip.admin, outside this
// scan, and is needed by PacketWorkflowActionServiceImpl. HttpFilterConfig registers ReqResFilter
// (ContentCachingRequestWrapper) for every request, as it does in the merged application;
// masterdata no longer registers its own copy of that filter, and its exception handler
// and response-body advice read the cached request body. UnmappedPathExceptionHandler answers
// requests that no controller maps under /v1/masterdata, as it does in the application.
// LocalDateLocalTimeConfig (in io.mosip.mergedadmin.config) provides the application's ObjectMapper.
@SpringBootApplication(exclude = { DataSourceAutoConfiguration.class,
		DataSourceTransactionManagerAutoConfiguration.class, HibernateJpaAutoConfiguration.class })
@ComponentScan(basePackages = {"io.mosip.masterdata.*","io.mosip.kernel.core.datamapper.*",
		"io.mosip.kernel.core.websub.*","io.mosip.kernel.idgenerator.regcenterid.*","io.mosip.kernel.idgenerator.machineid.*"
		,"io.mosip.kernel.websub.api.*","io.mosip.kernel.applicanttype.*","io.mosip.kernel.core.idgenerator.*"}
)
@Import(value = {TestConfig.class, TestSecurityConfig.class, MasterDataSourceConfig.class, RestClient.class,
		HttpFilterConfig.class, LocalDateLocalTimeConfig.class, UnmappedPathExceptionHandler.class})
public class TestBootApplication {

	/**
	 * Function to run the Master-Data-Service application
	 * 
	 * @param args The arguments to pass will executing the main function
	 */
	public static void main(String[] args) {
		SpringApplication.run(TestBootApplication.class, args);
	}

}