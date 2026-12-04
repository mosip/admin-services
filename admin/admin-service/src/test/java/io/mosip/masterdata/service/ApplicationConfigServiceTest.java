package io.mosip.masterdata.service;

import static org.junit.Assert.assertNotNull;

import java.util.Map;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.junit4.SpringRunner;

import io.mosip.kernel.core.websub.model.EventModel;
import io.mosip.kernel.core.websub.spi.PublisherClient;
import io.mosip.masterdata.dto.getresponse.ApplicationConfigResponseDto;
import io.mosip.masterdata.service.ApplicationConfigService;
import io.mosip.masterdata.service.TemplateService;
import io.mosip.masterdata.TestBootApplication;

@SpringBootTest(classes = TestBootApplication.class)
@RunWith(SpringRunner.class)
@AutoConfigureMockMvc
public class ApplicationConfigServiceTest {
	
	@MockitoBean
	private PublisherClient<String,EventModel,HttpHeaders> publisher;
	
	@MockitoBean
	private TemplateService templateService;

	@Autowired
	private ApplicationConfigService applicationConfigService;

	@Test
	public void getConfigValuesTest() {
		Map<String,String> response = applicationConfigService.getConfigValues();
		assertNotNull(response);
	}

	@Test
	public void getLanguageConfigDetailsTest() {
		ApplicationConfigResponseDto response = applicationConfigService.getLanguageConfigDetails();
		assertNotNull(response);

	}

}
