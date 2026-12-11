/*
 * Copyright (C) 2018 DENTSU SOKEN INC. All Rights Reserved.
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

package org.iplass.gem.command.generic.search;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.iplass.gem.command.Constants;
import org.iplass.gem.command.GemResourceBundleUtil;
import org.iplass.mtp.entity.Entity;
import org.iplass.mtp.entity.query.OrderBy;
import org.iplass.mtp.entity.query.PreparedQuery;
import org.iplass.mtp.entity.query.SortSpec;
import org.iplass.mtp.entity.query.SortSpec.SortType;
import org.iplass.mtp.entity.query.Where;
import org.iplass.mtp.entity.query.condition.Condition;
import org.iplass.mtp.entity.query.condition.expr.And;
import org.iplass.mtp.util.StringUtil;
import org.iplass.mtp.view.filter.EntityFilter;
import org.iplass.mtp.view.filter.EntityFilterItem;
import org.iplass.mtp.view.generic.element.section.FilterSetting;
import org.iplass.mtp.view.generic.element.section.SearchConditionSection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SearchListContext extends SearchContextBase {

	private static Logger logger = LoggerFactory.getLogger(SearchListContext.class);

	private EntityFilter filter;

	public void setFilter(EntityFilter filter) {
		this.filter = filter;
	}

	private Optional<EntityFilterItem> getFilterItem() {
		String filterName = getRequest().getParam(Constants.FILTER_NAME);
		if (filter == null || StringUtil.isEmpty(filterName)) {
			return Optional.empty();
		}
		return Optional.ofNullable(filter.getItem(filterName));
	}

	@Override
	public Where getWhere() {
		Where where = new Where();

		List<Condition> conditions = new ArrayList<>();
		Optional<EntityFilterItem> filter = getFilterItem();

		if (filter.isPresent() && filter.get()
				.getCondition() != null) {
			conditions.add(new PreparedQuery(filter.get()
					.getCondition()).condition(null));
		}
		Condition defaultCond = getDefaultCondition();
		if (defaultCond != null) {
			if (filter.isEmpty()
					|| (getConditionSection().isUseDefaultConditionWithFilterDefinition())) {
				conditions.add(defaultCond);
			}
		}
		if (!conditions.isEmpty()) {
			And and = new And(conditions);
			where.setCondition(and);
		}

		return where;
	}

	@Override
	public OrderBy getOrderBy() {
		Optional<String> requestSortKey = getRequestSortKey();
		Optional<EntityFilterItem> filter = getFilterItem();
		SearchConditionSection conditionSection = getConditionSection();

		if (filter.isPresent()) {
			return getOrderByWithFilter(requestSortKey, filter, new SortSpec(Entity.UPDATE_DATE, SortType.DESC));
		}

		return getOrderByWithConditionSection(requestSortKey, conditionSection, new SortSpec(Entity.UPDATE_DATE, SortType.DESC))
				.orElse(null);
	}

	@Override
	protected Integer getOffset() {
		String _offset = getRequest().getParam(Constants.SEARCH_OFFSET);
		String topViewListOffset = getRequest().getParam(Constants.TOPVIEW_LIST_OFFSET);

		int offset = 0;
		try {
			offset = Integer.parseInt(_offset);
		} catch (NumberFormatException e) {
			if (logger.isDebugEnabled()) {
				logger.debug("parse number faild.", e);
			}
		}

		if (StringUtil.isNotEmpty(topViewListOffset)) {
			offset = Integer.parseInt(topViewListOffset);
		}

		return offset;
	}

	@Override
	public boolean checkParameter() {
		String filterName = getRequest().getParam(Constants.FILTER_NAME);
		if (StringUtil.isEmpty(filterName)) {
			return true;
		}
		if (getFilterItem().isEmpty()) {
			return rejectParameter("command.generic.search.SearchListContext.filterSettingNotFoundErr");
		}

		SearchConditionSection conditionSection = getConditionSection();
		if (conditionSection == null) {
			return rejectParameter("command.generic.search.SearchListContext.targetFilterSettingNotFoundErr");
		}

		List<FilterSetting> filterSettings = conditionSection.getFilterSetting();
		if (filterSettings.isEmpty()) {
			return true;
		}

		boolean isAllowed = filterSettings.stream()
				.anyMatch(filterSetting -> filterSetting != null && filterName.equals(filterSetting.getFilterName()));
		if (!isAllowed) {
			return rejectParameter("command.generic.search.SearchListContext.targetFilterSettingNotFoundErr");
		}
		return true;
	}

	private boolean rejectParameter(String messageKey) {
		getRequest().setAttribute(Constants.MESSAGE, GemResourceBundleUtil.resourceString(messageKey));
		return false;
	}

}
