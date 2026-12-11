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

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.iplass.mtp.entity.Entity;
import org.iplass.mtp.entity.EntityManager;
import org.iplass.mtp.entity.query.Query;
import org.iplass.mtp.entity.query.condition.Condition;
import org.iplass.mtp.entity.query.condition.expr.And;
import org.iplass.mtp.entity.query.condition.predicate.Equals;
import org.iplass.mtp.entity.query.condition.predicate.In;
import org.iplass.mtp.util.StringUtil;
import org.iplass.mtp.view.generic.EntityViewManager;
import org.iplass.mtp.view.generic.SearchFormView;
import org.iplass.mtp.view.generic.element.section.SearchConditionSection;
import org.iplass.mtp.view.generic.element.section.SearchResultSection;

/**
 * 検索ビューの削除・一括更新・CSVアップロードの操作設定とデフォルト検索条件を扱います。
 */
public final class ViewOperationCheckUtil {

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
		if (section == null || StringUtil.isEmpty(section.getDefaultCondition())) {
			return null;
		}
		return entityViewManager.getSearchConditionSectionDefaultCondition(definitionName, section);
	}

	public static boolean areSelectedEntitiesWithinDefaultCondition(EntityManager entityManager,
			EntityViewManager entityViewManager, String definitionName, SearchFormView searchView, boolean versionedEntity,
			Collection<? extends Entity> selectedEntities) {
		if (searchView == null) {
			return false;
		}
		SearchConditionSection conditionSection = searchView.getCondSection();
		if (conditionSection == null || StringUtil.isBlank(conditionSection.getDefaultCondition())) {
			return true;
		}
		if (selectedEntities == null) {
			return false;
		}
		if (selectedEntities.isEmpty()) {
			return true;
		}

		Condition defaultCondition = getDefaultCondition(entityViewManager, definitionName, conditionSection);
		if (defaultCondition == null) {
			return false;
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

		return countMatchingEntities(entityManager, definitionName, currentEntities, false, defaultCondition)
				+ countMatchingEntities(entityManager, definitionName, versionedEntities, true, defaultCondition) == currentEntities.size()
						+ versionedEntities.size();
	}

	private static long countMatchingEntities(EntityManager entityManager, String definitionName, Set<SelectedEntity> selectedEntities,
			boolean versioned, Condition defaultCondition) {
		List<SelectedEntity> entities = new ArrayList<>(selectedEntities);
		long matchingCount = 0;
		for (int start = 0; start < entities.size(); start += IN_CLAUSE_BATCH_SIZE) {
			List<SelectedEntity> batch = entities.subList(start, Math.min(start + IN_CLAUSE_BATCH_SIZE, entities.size()));
			Query query = new Query().from(definitionName)
					.where(new And(createSelectedEntityCondition(batch, versioned), (Condition) defaultCondition.copy()));
			if (versioned) {
				query.selectDistinct(Entity.OID, Entity.VERSION);
			} else {
				query.selectDistinct(Entity.OID);
			}
			query.setVersioned(versioned);
			matchingCount += entityManager.count(query);
		}
		return matchingCount;
	}

	private static Condition createSelectedEntityCondition(List<SelectedEntity> selectedEntities, boolean versioned) {
		if (selectedEntities.size() == 1) {
			SelectedEntity selectedEntity = selectedEntities.get(0);
			if (versioned) {
				return new And(new Equals(Entity.OID, selectedEntity.oid()), new Equals(Entity.VERSION, selectedEntity.version()));
			}
			return new Equals(Entity.OID, selectedEntity.oid());
		}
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
