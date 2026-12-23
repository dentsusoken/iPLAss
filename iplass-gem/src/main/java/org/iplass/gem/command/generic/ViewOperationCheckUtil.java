/*
 * Copyright (C) 2026 DENTSU SOKEN INC. All Rights Reserved.
 *
 * Unless you have purchased a commercial license,
 * the following license terms apply:
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as
 * published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */

package org.iplass.gem.command.generic;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.iplass.gem.command.Constants;
import org.iplass.mtp.command.RequestContext;
import org.iplass.mtp.command.RequestContextWrapper;
import org.iplass.mtp.entity.Entity;
import org.iplass.mtp.entity.EntityManager;
import org.iplass.mtp.entity.permission.EntityPermission;
import org.iplass.mtp.entity.query.Query;
import org.iplass.mtp.entity.query.condition.Condition;
import org.iplass.mtp.entity.query.condition.expr.And;
import org.iplass.mtp.entity.query.condition.predicate.In;
import org.iplass.mtp.impl.command.RequestContextHolder;
import org.iplass.mtp.util.StringUtil;
import org.iplass.mtp.view.generic.EntityViewManager;
import org.iplass.mtp.view.generic.SearchFormView;
import org.iplass.mtp.view.generic.element.section.SearchConditionSection;
import org.iplass.mtp.view.generic.element.section.SearchResultSection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 検索ビューの削除・一括更新・CSVアップロードの操作設定とデフォルト検索条件を扱います。
 */
public final class ViewOperationCheckUtil {

	private static final Logger logger = LoggerFactory.getLogger(ViewOperationCheckUtil.class);
	private static final String SEARCH_COND_PARAMS_PRESENT = "__searchCondParamsPresent";
	private static final String SEARCH_COND_PARAM_PREFIX = "__searchCondParam_";
	private static final int IN_CLAUSE_BATCH_SIZE = 500;

	private ViewOperationCheckUtil() {
	}

	public static boolean isDeleteEnabled(SearchFormView searchView) {
		SearchResultSection section = searchView != null ? searchView.getResultSection() : null;
		return section != null && !section.isHideDelete();
	}

	public static boolean isBulkUpdateEnabled(SearchFormView searchView) {
		SearchResultSection section = searchView != null ? searchView.getResultSection() : null;
		return section != null && section.isShowBulkUpdate();
	}

	public static boolean isCsvUploadEnabled(SearchFormView searchView) {
		SearchConditionSection section = searchView != null ? searchView.getCondSection() : null;
		return section != null && !section.isHideCsvUpload();
	}

	public static Condition getDefaultCondition(EntityViewManager entityViewManager, String definitionName,
			SearchConditionSection section) {
		if (section == null || StringUtil.isBlank(section.getDefaultCondition())) {
			return null;
		}
		return entityViewManager.getSearchConditionSectionDefaultCondition(definitionName, section);
	}

	public static boolean areSelectedEntitiesWithinDefaultCondition(EntityManager entityManager,
			EntityViewManager entityViewManager, String definitionName, SearchFormView searchView, boolean versionedEntity,
			Collection<? extends Entity> selectedEntities, RequestContext request) {
		SearchConditionSection conditionSection = searchView.getCondSection();
		if (conditionSection == null || StringUtil.isBlank(conditionSection.getDefaultCondition())) {
			return true;
		}
		if (selectedEntities.isEmpty()) {
			return true;
		}

		Condition defaultCondition = getDefaultCondition(entityViewManager, definitionName, conditionSection, request);
		if (defaultCondition == null) {
			return true;
		}

		Set<SelectedEntity> currentEntities = new LinkedHashSet<>();
		Set<SelectedEntity> versionedEntities = new LinkedHashSet<>();
		for (Entity selectedEntity : selectedEntities) {
			if (selectedEntity == null || StringUtil.isBlank(selectedEntity.getOid())) {
				return false;
			}
			Long version = selectedEntity.getVersion();
			if (versionedEntity && version != null) {
				versionedEntities.add(new SelectedEntity(selectedEntity.getOid(), version));
			} else {
				currentEntities.add(new SelectedEntity(selectedEntity.getOid(), null));
			}
		}

		// 一覧の検索と同じ版・言語・限定条件で評価する
		boolean versionedSearch = isVersionedSearch(searchView, versionedEntity, request);
		boolean localized = searchView.isLocalizationData();
		List<String> withoutConditionReferenceName = searchView.getWithoutConditionReferenceName();
		long matchingCount = EntityPermission.doQueryAs(
				withoutConditionReferenceName != null ? withoutConditionReferenceName.toArray(String[]::new) : null,
				() -> countMatchingEntities(entityManager, definitionName, currentEntities, false,
						!versionedEntity && versionedSearch, localized, defaultCondition)
						+ countMatchingEntities(entityManager, definitionName, versionedEntities, true,
								versionedSearch, localized, defaultCondition));
		return matchingCount == currentEntities.size() + versionedEntities.size();
	}

	/**
	 * 選択元の一覧が、全バージョン検索または保存時の版での参照先検索だったかを返します。
	 */
	private static boolean isVersionedSearch(SearchFormView searchView, boolean versionedEntity, RequestContext request) {
		boolean detailSearch = Constants.SEARCH_TYPE_DETAIL.equals(getSearchConditionParam(request, Constants.SEARCH_TYPE));
		if (versionedEntity) {
			return "1".equals(getSearchConditionParam(request,
					detailSearch ? Constants.SEARCH_ALL_VERSION_DETAIL : Constants.SEARCH_ALL_VERSION));
		}
		return searchView.isCanVersionedReferenceSearchForNoneVersionedEntity()
				&& "1".equals(getSearchConditionParam(request,
						detailSearch ? Constants.SEARCH_SAVED_VERSION_DETAIL : Constants.SEARCH_SAVED_VERSION));
	}

	private static String getSearchConditionParam(RequestContext request, String name) {
		return request.getParam("true".equals(request.getParam(SEARCH_COND_PARAMS_PRESENT)) ? SEARCH_COND_PARAM_PREFIX + name : name);
	}

	private static Condition getDefaultCondition(EntityViewManager entityViewManager, String definitionName,
			SearchConditionSection section, RequestContext request) {
		if (!"true".equals(request.getParam(SEARCH_COND_PARAMS_PRESENT))) {
			return getDefaultCondition(entityViewManager, definitionName, section);
		}

		Map<String, String[]> searchParams = getSearchConditionParams(request);
		RequestContextWrapper searchRequest = new RequestContextWrapper(request);
		List<String> parameterNames = new ArrayList<>();
		for (Iterator<String> names = searchRequest.getParamNames(); names.hasNext();) {
			parameterNames.add(names.next());
		}
		for (String parameterName : parameterNames) {
			searchRequest.setParams(parameterName, null);
		}
		searchParams.forEach(searchRequest::setParams);

		RequestContext currentRequest = RequestContextHolder.getCurrent();
		try {
			RequestContextHolder.setCurrent(searchRequest);
			return getDefaultCondition(entityViewManager, definitionName, section);
		} finally {
			RequestContextHolder.setCurrent(currentRequest);
		}
	}

	private static Map<String, String[]> getSearchConditionParams(RequestContext request) {
		Map<String, String[]> searchParams = new LinkedHashMap<>();
		for (Iterator<String> names = request.getParamNames(); names.hasNext();) {
			String parameterName = names.next();
			if (!parameterName.startsWith(SEARCH_COND_PARAM_PREFIX)) {
				continue;
			}

			String searchParamName;
			try {
				searchParamName = URLDecoder.decode(parameterName.substring(SEARCH_COND_PARAM_PREFIX.length()), StandardCharsets.UTF_8);
			} catch (IllegalArgumentException e) {
				logger.debug("Skip malformed search condition parameter name: {}", parameterName, e);
				continue;
			}
			if (searchParamName.isEmpty()) {
				continue;
			}

			searchParams.put(searchParamName, request.getParams(parameterName));
		}
		return searchParams;
	}

	private static long countMatchingEntities(EntityManager entityManager, String definitionName, Set<SelectedEntity> selectedEntities,
			boolean specifyVersion, boolean versionedSearch, boolean localized, Condition defaultCondition) {
		List<SelectedEntity> entities = new ArrayList<>(selectedEntities);
		long matchingCount = 0;
		for (int start = 0; start < entities.size(); start += IN_CLAUSE_BATCH_SIZE) {
			List<SelectedEntity> batch = entities.subList(start, Math.min(start + IN_CLAUSE_BATCH_SIZE, entities.size()));
			Query query = new Query().from(definitionName)
					.where(new And(createSelectedEntityCondition(batch, specifyVersion), (Condition) defaultCondition.copy()));
			if (specifyVersion) {
				query.selectDistinct(Entity.OID, Entity.VERSION);
			} else {
				query.selectDistinct(Entity.OID);
			}
			query.setVersioned(versionedSearch);
			query.setLocalized(localized);
			matchingCount += entityManager.count(query);
		}
		return matchingCount;
	}

	private static Condition createSelectedEntityCondition(List<SelectedEntity> selectedEntities, boolean versioned) {
		if (versioned) {
			Object[][] selectedKeys = selectedEntities.stream()
					.map(selectedEntity -> new Object[] { selectedEntity.oid(), selectedEntity.version() })
					.toArray(Object[][]::new);
			return new In(new String[] { Entity.OID, Entity.VERSION }, selectedKeys);
		}
		Object[] selectedOids = selectedEntities.stream()
				.map(SelectedEntity::oid)
				.toArray();
		return new In(Entity.OID, selectedOids);
	}

	private record SelectedEntity(String oid, Long version) {
	}
}
