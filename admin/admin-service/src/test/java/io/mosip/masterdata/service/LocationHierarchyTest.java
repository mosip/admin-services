package io.mosip.masterdata.service;

import io.mosip.masterdata.entity.Location;
import io.mosip.masterdata.repository.LocationRepository;
import io.mosip.masterdata.service.impl.LocationServiceImpl;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.mock;

@RunWith(MockitoJUnitRunner.class)
public class LocationHierarchyTest {

	@Mock
	List<Location> mockList;
	@Mock
	LocationRepository locationRepo;
	@InjectMocks
	LocationServiceImpl locationService;

	List<Location> locationHierarchies = null;

	@Before
	public void Setup() {

		locationHierarchies = new ArrayList<>();
		Location locationHierarchy = new Location();
		locationHierarchy.setCode("IND");
		locationHierarchy.setName("INDIA");
		locationHierarchy.setHierarchyLevel((short) 0);
		locationHierarchy.setHierarchyName(null);
		locationHierarchy.setParentLocCode(null);
		locationHierarchy.setLangCode("HIN");
		locationHierarchy.setCreatedBy("dfs");
		locationHierarchy.setUpdatedBy("sdfsd");
		locationHierarchy.setIsActive(true);
		locationHierarchies.add(locationHierarchy);
		Location locationHierarchy1 = new Location();
		locationHierarchy1.setCode("KAR");
		locationHierarchy1.setName("KARNATAKA");
		locationHierarchy1.setHierarchyLevel((short) 1);
		locationHierarchy1.setHierarchyName(null);
		locationHierarchy1.setParentLocCode("TEST");
		locationHierarchy1.setLangCode("KAN");
		locationHierarchy1.setCreatedBy("dfs");
		locationHierarchy1.setUpdatedBy("sdfsd");
		locationHierarchy1.setIsActive(true);
		locationHierarchies.add(locationHierarchy1);

	}

	@Ignore
	@Test
	public void getParentListTest() throws Exception {
		/*
		 * LocationHierarchyImpl locationHierarchyImpl = new LocationHierarchyImpl();
		 * PowerMockito.spy(locationHierarchyImpl);
		 */
		/*
		 * PowerMockito.doReturn(locationHierarchies).when(locationHierarchyImpl,
		 * "getLocationHierarchyList", Mockito.anyString(), Mockito.anyString());
		 */

		@SuppressWarnings("unchecked")
		List<Location> mockPoint = mock(List.class);

		// getLocationHierarchyList (private) only delegates to the repository, so stub the repository
		//FieldSetter.setField(hierarchyImplSpy, LocationServiceImpl.class.getDeclaredField("parentHierarchyList"),
		//		mockList);
		Mockito.doReturn(mockPoint).when(locationRepo).findLocationHierarchyByCodeAndLanguageCode(ArgumentMatchers.any(),
				ArgumentMatchers.any());

		// PowerMockito.whenNew(Locat)

		// PowerMockito.doReturn(locationHierarchies).when(
		// locationRepo.findLocationHierarchyByCodeAndLanguageCode(Mockito.anyString(),
		// Mockito.anyString()));

		ReflectionTestUtils.invokeMethod(locationService, "getParentList", "KAR", "KAN", mockPoint);
	}

}
