package io.mosip.masterdata.controller;

import static org.mockito.Mockito.doNothing;

import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.HttpHeaders;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import io.mosip.kernel.core.websub.model.EventModel;
import io.mosip.kernel.core.websub.spi.PublisherClient;
import io.mosip.masterdata.TestBootApplication;
import io.mosip.masterdata.utils.MasterDataTest;
import io.mosip.masterdata.utils.AuditUtil;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = TestBootApplication.class)
@AutoConfigureMockMvc
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class RegistrationCenterDeviceHistoryControllerTest {
	@Autowired
	public MockMvc mockMvc;

	@MockitoBean
	private PublisherClient<String, EventModel, HttpHeaders> publisher;

	@MockitoBean
	private AuditUtil auditUtil;
	private ObjectMapper mapper;
	
	@Before
	public void setUp() {
		mapper = new ObjectMapper();
		mapper.registerModule(new JavaTimeModule());
		doNothing().when(auditUtil).auditRequest(Mockito.anyString(), Mockito.anyString(), Mockito.anyString(),Mockito.anyString());
	}
	
	@Test
	@WithUserDetails("global-admin")
	public void t001getRegCentDevHistByregCentIdDevIdEffTimeTest() throws Exception {
		MasterDataTest.checkResponse(
				mockMvc.perform(MockMvcRequestBuilders.get("/registrationcenterdevicehistory/10001/3000021/2018-12-12T10:10:30.956Z")).andReturn(),
				null);
	}
	

	@Test
	@WithUserDetails("global-admin")
	public void t001getRegCentDevHistByregCentIdDevIdEffTimeTest1() throws Exception {
		MasterDataTest.checkResponse(
				mockMvc.perform(MockMvcRequestBuilders.get("/registrationcenterdevicehistory/10001/3000021/2018-12-1210:10:30.956Z")).andReturn(),
				"KER-MSD-033");
	}
	
	@Test
	@WithUserDetails("global-admin")
	public void t001getRegCentDevHistByregCentIdDevIdEffTimeTest2() throws Exception {
		MasterDataTest.checkResponse(
				mockMvc.perform(MockMvcRequestBuilders.get("/registrationcenterdevicehistory/10001/300021/2018-12-12T10:10:30.956Z")).andReturn(),
				"KER-MSD-133");
	}

}
