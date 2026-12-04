/**
 * 
 */
package io.mosip.masterdata.utils;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.HttpHeaders;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.junit4.SpringRunner;

import io.mosip.kernel.core.websub.model.EventModel;
import io.mosip.kernel.core.websub.spi.PublisherClient;
import io.mosip.masterdata.dto.LocationDto;
import io.mosip.masterdata.entity.Location;
import io.mosip.masterdata.service.TemplateService;
import io.mosip.masterdata.utils.MasterdataCreationUtil;

/**
 * @author Ramadurai Pandian
 *
 */
@SpringBootTest
@RunWith(SpringRunner.class)
public class MasterdataCreationUtilTest {

	@MockitoBean
	private MasterdataCreationUtil masterdataCreationUtil;
	
	@MockitoBean
	private PublisherClient<String,EventModel,HttpHeaders> publisher;
	
	@MockitoBean
	private TemplateService templateService;

	private String id;

	@Test
	@WithUserDetails("zonal-admin")
	public void createPrimaryMasterDataTest()
			throws IllegalArgumentException, IllegalAccessException, NoSuchFieldException, SecurityException {
		LocationDto location = new LocationDto();
		short hlevel = (short) 4;
		location.setCode("");
		location.setLangCode("eng");
		location.setHierarchyLevel(hlevel);
		location.setHierarchyName("Zone");
		location.setIsActive(false);
		location.setName("Essaouira");
		location.setParentLocCode("RAB");
		location = masterdataCreationUtil.createMasterData(Location.class, location);
	}

	@Test
	@WithUserDetails("zonal-admin")
	public void createSecondaryMasterDataTest()
			throws IllegalArgumentException, IllegalAccessException, NoSuchFieldException, SecurityException {
		LocationDto location = new LocationDto();
		short hlevel = (short) 4;
		location.setCode("test");
		location.setLangCode("ara");
		location.setHierarchyLevel(hlevel);
		location.setHierarchyName("Zone");
		location.setIsActive(false);
		location.setName("الصويرة");
		location.setParentLocCode("RAB");
		location = masterdataCreationUtil.createMasterData(Location.class, location);
	}

}
