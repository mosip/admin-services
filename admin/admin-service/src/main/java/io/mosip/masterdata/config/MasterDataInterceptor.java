package io.mosip.masterdata.config;

import java.io.Serializable;
import java.lang.reflect.Field;

import jakarta.persistence.Embeddable;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;

import org.hibernate.Interceptor;
import org.hibernate.type.Type;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import io.mosip.masterdata.validator.ValidLangCode;

/**
 * @author Bal Vikash Sharma
 *
 */
@Component
public class MasterDataInterceptor implements Interceptor, Serializable {

	private static final Logger LOGGER = LoggerFactory.getLogger(MasterDataInterceptor.class);

	/**
	 * 
	 */
	private static final long serialVersionUID = -5768623208162589496L;

	/*
	 * (non-Javadoc)
	 * 
	 * @see org.hibernate.Interceptor#onRemove(java.lang.Object,
	 * java.lang.Object, java.lang.Object[], java.lang.String[],
	 * org.hibernate.type.Type[])
	 */
	@Override
	public void onRemove(Object entity, Object id, Object[] state, String[] propertyNames, Type[] types) {

		LOGGER.info("Delete call for : {}", entity.getClass().getSimpleName());
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see org.hibernate.Interceptor#onFlushDirty(java.lang.Object,
	 * java.lang.Object, java.lang.Object[], java.lang.Object[],
	 * java.lang.String[], org.hibernate.type.Type[])
	 */
	@Override
	public boolean onFlushDirty(Object entity, Object id, Object[] currentState, Object[] previousState,
			String[] propertyNames, Type[] types) {
		LOGGER.info("Update call for : {}", entity.getClass().getSimpleName());
		return false;
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see org.hibernate.Interceptor#onLoad(java.lang.Object,
	 * java.lang.Object, java.lang.Object[], java.lang.String[],
	 * org.hibernate.type.Type[])
	 */
	@Override
	public boolean onLoad(Object entity, Object id, Object[] state, String[] propertyNames, Type[] types) {

		LOGGER.info("Get call for : {}", entity.getClass().getSimpleName());
		return false;
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see org.hibernate.Interceptor#onPersist(java.lang.Object,
	 * java.lang.Object, java.lang.Object[], java.lang.String[],
	 * org.hibernate.type.Type[])
	 */
	@Override
	public boolean onPersist(Object entity, Object id, Object[] state, String[] propertyNames, Type[] types) {

		Field[] fields = entity.getClass().getDeclaredFields();

		for (Field field : fields) {
			if (field.getType().isAnnotationPresent(Embeddable.class)) {
				try {
					field.setAccessible(true);
					Object value = field.get(entity);
					Field[] idVar = value.getClass().getDeclaredFields();
					for (Field f : idVar) {
						setValueToUpperCase(value, f);
					}
					field.setAccessible(false);
				} catch (IllegalArgumentException | IllegalAccessException e) {
					LOGGER.error(e.getMessage());
				}

			} else if (field.getType().isAnnotationPresent(Id.class)) {

			} else if (field.getType().isAnnotationPresent(IdClass.class)) {

			} else if (field.getType().isAnnotationPresent(ValidLangCode.class)) {
				field.setAccessible(true);
				try {
					Object value = field.get(entity);
					setValueToUpperCase(value, field);
				} catch (IllegalArgumentException | IllegalAccessException e) {
					LOGGER.error(e.getMessage());
				}

				field.setAccessible(false);
			}
		}
		LOGGER.info("Create call for : {}", entity.getClass().getSimpleName());
		return false;

	}

	private void setValueToUpperCase(Object value, Field f) throws IllegalAccessException {
		if (f.getType().isAssignableFrom(String.class)) {
			f.setAccessible(true);
			String str = (String) f.get(value);
			f.set(value, str.toUpperCase());
			f.setAccessible(false);
		}
	}

}
