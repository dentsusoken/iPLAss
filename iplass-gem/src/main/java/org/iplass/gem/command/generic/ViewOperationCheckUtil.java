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
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import org.iplass.gem.command.Constants;
import org.iplass.gem.command.GemResourceBundleUtil;
import org.iplass.mtp.ManagerLocator;
import org.iplass.mtp.auth.AuthContext;
import org.iplass.mtp.command.RequestContext;
import org.iplass.mtp.command.RequestContextWrapper;
import org.iplass.mtp.entity.Entity;
import org.iplass.mtp.entity.EntityManager;
import org.iplass.mtp.entity.EntityRuntimeException;
import org.iplass.mtp.entity.permission.EntityPermission;
import org.iplass.mtp.entity.query.PreparedQuery;
import org.iplass.mtp.entity.query.Query;
import org.iplass.mtp.entity.query.condition.Condition;
import org.iplass.mtp.entity.query.condition.expr.And;
import org.iplass.mtp.entity.query.condition.predicate.In;
import org.iplass.mtp.entity.query.condition.predicate.IsNotNull;
import org.iplass.mtp.impl.command.RequestContextHolder;
import org.iplass.mtp.util.StringUtil;
import org.iplass.mtp.utilityclass.definition.UtilityClassDefinitionManager;
import org.iplass.mtp.view.filter.EntityFilterManager;
import org.iplass.mtp.view.generic.EntityViewManager;
import org.iplass.mtp.view.generic.SearchFormView;
import org.iplass.mtp.view.generic.SearchQueryContext;
import org.iplass.mtp.view.generic.SearchQueryInterrupter;
import org.iplass.mtp.view.generic.SearchQueryInterrupter.SearchQueryType;
import org.iplass.mtp.view.generic.element.section.FilterSetting;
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

	public static boolean isFilterNameAllowed(String filterName, SearchConditionSection section) {
		List<FilterSetting> filterSettings = section.getFilterSetting();
		return filterSettings.isEmpty() || filterSettings.stream()
				.anyMatch(filterSetting -> filterSetting != null && filterName.equals(filterSetting.getFilterName()));
	}

	/**
	 * 選択されたデータのうち、実際に操作する版がデフォルト検索条件の範囲内かを返します。
	 * 定型検索の一覧から選択された場合は、一覧と同じフィルタの条件を満たすデータも範囲内とします。
	 * @param specificVersion 選択された版だけを操作する場合は true、現行版または全版を操作する場合は false
	 */
	public static boolean areSelectedEntitiesWithinDefaultCondition(EntityManager entityManager,
			EntityViewManager entityViewManager, String definitionName, SearchFormView searchView, boolean versionedEntity,
			boolean specificVersion, Collection<? extends Entity> selectedEntities, RequestContext request) {
		SearchConditionSection conditionSection = searchView.getCondSection();
		if (conditionSection == null || StringUtil.isBlank(conditionSection.getDefaultCondition())) {
			return true;
		}
		if (selectedEntities.isEmpty()) {
			return true;
		}
		if (selectedEntities.stream()
				.anyMatch(entity -> entity == null || StringUtil.isBlank(entity.getOid()))) {
			return false;
		}

		RequestContext searchRequest = createSearchRequest(request);
		Condition defaultCondition = withCurrentRequest(searchRequest,
				() -> getDefaultCondition(entityViewManager, definitionName, conditionSection));
		if (defaultCondition == null) {
			return true;
		}

		boolean versionedSearch = isVersionedSearch(searchView, versionedEntity, searchRequest);
		Map<String, Long> currentVersions = !versionedEntity || specificVersion ? Map.of()
				: AuthContext.doPrivileged(() -> searchCurrentVersions(entityManager, definitionName, selectedEntities));
		// DBによってはOIDの末尾の空白や大文字・小文字が区別されないため、表記の異なるOIDは拒否します。
		if (!selectedEntities.stream()
				.map(Entity::getOid)
				.collect(Collectors.toSet())
				.containsAll(currentVersions.keySet())) {
			return false;
		}

		Set<SelectedEntity> currentEntities = new LinkedHashSet<>();
		Set<SelectedEntity> versionedEntities = new LinkedHashSet<>();
		for (Entity selectedEntity : selectedEntities) {
			String oid = selectedEntity.getOid();
			// 現行版を操作するときは現行版を、選択された版だけを操作するときや現行版がないときは選択された版を確認します。
			Long version = versionedEntity ? currentVersions.getOrDefault(oid, selectedEntity.getVersion()) : null;
			(version == null ? currentEntities : versionedEntities).add(new SelectedEntity(oid, version));
		}

		// 一覧の検索と同じ版・言語・権限で評価する
		boolean localized = searchView.isLocalizationData();
		Predicate<Condition> allMatch = condition -> {
			SearchQueryContext queryContext = getSearchQueryContext(definitionName, searchView, versionedSearch, condition, searchRequest);
			Supplier<Long> counter = () -> countMatchingEntities(entityManager, definitionName, currentEntities, false,
					!versionedEntity && versionedSearch, localized, condition)
					+ countMatchingEntities(entityManager, definitionName, versionedEntities, true, versionedSearch, localized, condition);
			long matchingCount = queryContext.isDoPrivileged() ? AuthContext.doPrivileged(counter)
					: EntityPermission.doQueryAs(queryContext.getWithoutConditionReferenceName(), counter);
			return matchingCount == currentEntities.size() + versionedEntities.size();
		};
		return allMatch.test(defaultCondition) || getFilterCondition(definitionName, conditionSection, searchRequest).filter(allMatch)
				.isPresent();
	}

	/** 選択元の一覧が、デフォルト検索条件を併用しない定型検索だった場合に、フィルタの条件を返します。 */
	private static Optional<Condition> getFilterCondition(String definitionName, SearchConditionSection section,
			RequestContext searchRequest) {
		String filterName = searchRequest.getParam(Constants.FILTER_NAME);
		boolean filterOnly = Constants.SEARCH_TYPE_FIXED.equals(searchRequest.getParam(Constants.SEARCH_TYPE))
				&& StringUtil.isNotEmpty(filterName) && isFilterNameAllowed(filterName, section)
				&& !section.isUseDefaultConditionWithFilterDefinition() && !section.isHideFixedCondition();
		return Optional.ofNullable(filterOnly ? ManagerLocator.manager(EntityFilterManager.class)
				.get(definitionName) : null)
				.map(filter -> filter.getItem(filterName))
				.map(item -> item.getCondition() != null ? new PreparedQuery(item.getCondition()).condition(null)
						: new IsNotNull(Entity.OID)); // 条件のないフィルタは、すべてのデータが対象です。
	}

	/**
	 * カスタム検索処理から、特権実行の有無と限定条件を除外する参照先を取得します。
	 * クエリの変更は範囲チェックに反映しません。
	 */
	private static SearchQueryContext getSearchQueryContext(String definitionName, SearchFormView searchView, boolean versionedSearch,
			Condition condition, RequestContext searchRequest) {
		Query query = new Query().select(Entity.OID, Entity.VERSION)
				.from(definitionName)
				.where(new And((Condition) condition.copy()));
		query.setVersioned(versionedSearch);
		query.setLocalized(searchView.isLocalizationData());
		SearchQueryInterrupter interrupter = createInterrupter(searchView.getInterrupterName());
		return withCurrentRequest(searchRequest,
				() -> interrupter.beforeSearch(searchRequest, searchView, query, SearchQueryType.SEACH));
	}

	private static SearchQueryInterrupter createInterrupter(String className) {
		if (StringUtil.isEmpty(className)) {
			return new SearchQueryInterrupter() {
			};
		}
		try {
			return ManagerLocator.manager(UtilityClassDefinitionManager.class)
					.createInstanceAs(SearchQueryInterrupter.class, className);
		} catch (ClassNotFoundException e) {
			logger.error("{} can not instantiate.", className, e);
			throw new EntityRuntimeException(
					GemResourceBundleUtil.resourceString("command.generic.detail.DetailCommandContext.internalErr"));
		}
	}

	/**
	 * 選択元の一覧が、全バージョン検索または保存時の版での参照先検索だったかを返します。
	 */
	private static boolean isVersionedSearch(SearchFormView searchView, boolean versionedEntity, RequestContext searchRequest) {
		boolean detailSearch = Constants.SEARCH_TYPE_DETAIL.equals(searchRequest.getParam(Constants.SEARCH_TYPE));
		if (versionedEntity) {
			return "1".equals(searchRequest.getParam(detailSearch ? Constants.SEARCH_ALL_VERSION_DETAIL : Constants.SEARCH_ALL_VERSION));
		}
		return searchView.isCanVersionedReferenceSearchForNoneVersionedEntity()
				&& "1".equals(searchRequest.getParam(detailSearch ? Constants.SEARCH_SAVED_VERSION_DETAIL : Constants.SEARCH_SAVED_VERSION));
	}

	/**
	 * 選択元の一覧の検索条件だけをパラメータに持つリクエストを作成します。検索条件が送信されていない場合は元のリクエストを返します。
	 */
	private static RequestContext createSearchRequest(RequestContext request) {
		if (!"true".equals(request.getParam(SEARCH_COND_PARAMS_PRESENT))) {
			return request;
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
		return searchRequest;
	}

	private static <T> T withCurrentRequest(RequestContext request, Supplier<T> supplier) {
		RequestContext currentRequest = RequestContextHolder.getCurrent();
		try {
			RequestContextHolder.setCurrent(request);
			return supplier.get();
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

	/** 選択されたデータのうち、現行版があるデータの OID と現行版の番号を返します。 */
	private static Map<String, Long> searchCurrentVersions(EntityManager entityManager, String definitionName,
			Collection<? extends Entity> selectedEntities) {
		List<String> oids = selectedEntities.stream()
				.map(Entity::getOid)
				.distinct()
				.toList();
		Map<String, Long> currentVersions = new HashMap<>();
		for (int start = 0; start < oids.size(); start += IN_CLAUSE_BATCH_SIZE) {
			Query query = new Query().select(Entity.OID, Entity.VERSION)
					.from(definitionName)
					.where(new In(Entity.OID, oids.subList(start, Math.min(start + IN_CLAUSE_BATCH_SIZE, oids.size()))
							.toArray()));
			entityManager.search(query)
					.forEach(row -> currentVersions.put((String) row[0], (Long) row[1]));
		}
		return currentVersions;
	}

	private static long countMatchingEntities(EntityManager entityManager, String definitionName, Set<SelectedEntity> selectedEntities,
			boolean specifyVersion, boolean versionedSearch, boolean localized, Condition condition) {
		List<SelectedEntity> entities = new ArrayList<>(selectedEntities);
		long matchingCount = 0;
		for (int start = 0; start < entities.size(); start += IN_CLAUSE_BATCH_SIZE) {
			List<SelectedEntity> batch = entities.subList(start, Math.min(start + IN_CLAUSE_BATCH_SIZE, entities.size()));
			Query query = new Query().from(definitionName)
					.where(new And(createSelectedEntityCondition(batch, specifyVersion), (Condition) condition.copy()));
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
