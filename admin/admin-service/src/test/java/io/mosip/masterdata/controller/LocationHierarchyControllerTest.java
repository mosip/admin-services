package io.mosip.masterdata.controller;

import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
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
public class LocationHierarchyControllerTest {

	@Autowired
	public MockMvc mockMvc;

	@MockitoBean
	private PublisherClient<String, EventModel, HttpHeaders> publisher;

	@MockitoBean
	private AuditUtil auditUtil;
	
	//@Autowired
	//public LocationHierarchyRepository  locationRepo;

	private ObjectMapper mapper;

	@Before
	public void setUp() {

		mapper = new ObjectMapper();
		mapper.registerModule(new JavaTimeModule());
		
		/*LocationHierarchy lh=new LocationHierarchy();
		lh.setCreatedBy("superAdmin");
		lh.setHierarchyLevel((short)0);
		lh.setHierarchyLevelName("Country");
		lh.setIsActive(true);
		lh.setLangCode("eng");
		lh.setCreatedDateTime(LocalDateTime.now(ZoneId.of("UTC")));		
		locationRepo.save(lh);*/
	}

	@Test
	@WithUserDetails("global-admin")
	public void t001getModuleLangCodeTest() throws Exception {
		MasterDataTest.checkResponse(mockMvc.perform(MockMvcRequestBuilders.get("/locationHierarchyLevels/eng"))
				.andReturn(),null);

	}

	@Test
	@WithUserDetails("global-admin")
	public void t002getModuleLangCodeFailTest() throws Exception {
		MasterDataTest.checkResponse(mockMvc.perform(MockMvcRequestBuilders.get("/locationHierarchyLevels/eng11"))
				.andReturn(),"KER-MSD-398");
	}

	@Test
	@WithUserDetails("global-admin")
	public void t003getLocationHierarchyLevelTest() throws Exception {
		MasterDataTest.checkResponse(mockMvc.perform(MockMvcRequestBuilders.get("/locationHierarchyLevels"))
				.andReturn(),null);

	}
	
	@Test
	@WithUserDetails("global-admin")
	public void t003getLocationHierarchyLevelTest1() throws Exception {
		MasterDataTest.checkResponse(mockMvc.perform(MockMvcRequestBuilders.get("/locationHierarchyLevels").param("lastUpdated", "2018-12-1210:10:30.956Z"))
				.andReturn(),"KER-MSD-261");

	}
	@Test
	@WithUserDetails("global-admin")
	public void t003getLocationHierarchyLevelTest2() throws Exception {
		MasterDataTest.checkResponse(mockMvc.perform(MockMvcRequestBuilders.get("/locationHierarchyLevels").param("lastUpdated", "2018-12-12T10:10:30.956Z"))
				.andReturn(),null);

	}
	
	@Test
	@WithUserDetails("global-admin")
	public void t003getLocationHierarchyLevelTest3() throws Exception {
		MasterDataTest.checkResponse(mockMvc.perform(MockMvcRequestBuilders.get("/locationHierarchyLevels").param("lastUpdated", "2016-12-12T10:10:30.956Z"))
				.andReturn(),null);

	}
	
	

	@Test
	@WithUserDetails("global-admin")
	public void t004getLocationHierarchyLevelAndLangCodeTest() throws Exception {
		MasterDataTest.checkResponse(mockMvc.perform(MockMvcRequestBuilders.get("/locationHierarchyLevels/1/eng"))
				.andReturn(),null);

	}

	@Test
	@WithUserDetails("global-admin")
	public void t005getLocationHierarchyLevelAndLangCodeFailTest() throws Exception {
		MasterDataTest.checkResponse(mockMvc.perform(MockMvcRequestBuilders.get("/locationHierarchyLevels/1/eng1")).andReturn(),"KER-MSD-398");
		
	}

}
