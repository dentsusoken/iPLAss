/*
 * Copyright (C) 2014 DENTSU SOKEN INC. All Rights Reserved.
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

package org.iplass.gem.command.calendar.ref;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.Stream;

import org.iplass.gem.command.Constants;
import org.iplass.gem.command.generic.search.SearchFormViewData;
import org.iplass.mtp.ManagerLocator;
import org.iplass.mtp.command.Command;
import org.iplass.mtp.command.RequestContext;
import org.iplass.mtp.command.annotation.CommandClass;
import org.iplass.mtp.command.annotation.webapi.RestJson;
import org.iplass.mtp.command.annotation.webapi.WebApi;
import org.iplass.mtp.definition.LocalizedStringDefinition;
import org.iplass.mtp.entity.definition.EntityDefinition;
import org.iplass.mtp.entity.definition.EntityDefinitionManager;
import org.iplass.mtp.entity.definition.PropertyDefinition;
import org.iplass.mtp.entity.definition.properties.ReferenceProperty;
import org.iplass.mtp.view.calendar.EntityCalendar;
import org.iplass.mtp.view.calendar.EntityCalendarItem;
import org.iplass.mtp.view.calendar.EntityCalendarManager;
import org.iplass.mtp.view.filter.EntityFilter;
import org.iplass.mtp.view.filter.EntityFilterManager;
import org.iplass.mtp.view.generic.EntityView;
import org.iplass.mtp.view.generic.EntityViewManager;
import org.iplass.mtp.view.generic.FormViewUtil;
import org.iplass.mtp.view.generic.SearchFormView;
import org.iplass.mtp.view.generic.editor.BinaryPropertyEditor;
import org.iplass.mtp.view.generic.editor.NestProperty;
import org.iplass.mtp.view.generic.editor.PropertyEditor;
import org.iplass.mtp.view.generic.editor.ReferencePropertyEditor;
import org.iplass.mtp.view.generic.element.property.PropertyItem;
import org.iplass.mtp.web.template.TemplateUtil;
import org.iplass.mtp.webapi.definition.MethodType;
import org.iplass.mtp.webapi.definition.RequestType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * カレンダーフィルター設定コマンド
 * @author lis7zi
 */
@WebApi(
		name = GetCalendarFilterCommand.WEBAPI_NAME,
		accepts = RequestType.REST_JSON,
		methods = MethodType.POST,
		restJson = @RestJson(parameterName = "param"),
		results = "calendarFilterData",
		checkXRequestedWithHeader = true
)
@CommandClass(name = "gem/calendar/ref/GetCalendarFilterCommand", displayName = "カレンダーフィルター取得")
public final class GetCalendarFilterCommand implements Command {

	public static final String WEBAPI_NAME = "gem/calendar/ref/getCalendarFilter";

	private static Logger logger = LoggerFactory.getLogger(GetCalendarFilterCommand.class);

	/** EntityCalendarManager */
	private EntityCalendarManager ecm = null;

	/** EntityDefinitionManager */
	private EntityDefinitionManager edm = null;

	/** EntityFilterManager */
	private EntityFilterManager efm = null;

	/** EntityViewManager */
	EntityViewManager evm = null;

	/**
	 * コンストラクタ
	 */
	public GetCalendarFilterCommand() {
		ecm = ManagerLocator.getInstance()
				.getManager(EntityCalendarManager.class);
		edm = ManagerLocator.getInstance()
				.getManager(EntityDefinitionManager.class);
		efm = ManagerLocator.getInstance()
				.getManager(EntityFilterManager.class);
		evm = ManagerLocator.getInstance()
				.getManager(EntityViewManager.class);
	}

	@Override
	public String execute(RequestContext request) {
		String calendarName = request.getParam(Constants.CALENDAR_NAME);

		EntityCalendar ec = ecm.get(calendarName);
		List<CalendarFilterData> calendarFilterDataList = new ArrayList<>();

		if (ec != null) {
			for (EntityCalendarItem item : ec.getItems()) {
				createCalendarFilterData(item).ifPresent(calendarFilterDataList::add);
			}
		}

		request.setAttribute("calendarFilterData", calendarFilterDataList);
		return Constants.CMD_EXEC_SUCCESS;
	}

	/**
	 * カレンダー項目の条件指定用データを生成する。
	 *
	 * @param item カレンダー項目
	 * @return 条件指定用データ。検索画面が未定義の場合は空
	 */
	private Optional<CalendarFilterData> createCalendarFilterData(EntityCalendarItem item) {
		String defName = item.getDefinitionName();

		CalendarFilterData cfd = new CalendarFilterData();

		EntityDefinition ed = edm.get(defName);
		cfd.setEntityDefinition(ed);

		// TODO: 使われてないが。。消していいか？
		SearchFormViewData viewData = new SearchFormViewData();
		viewData.setEntityDefinition(ed);

		EntityView entityView = evm.get(defName);

		String viewName = item.getViewName();
		SearchFormView view = FormViewUtil.getSearchFormView(ed, entityView, viewName);

		if (view == null) {
			logger.warn("Entity [" + defName + "] is not defined SearchView [" + viewName + "], skip calendar condition.");
			return Optional.empty();
		}

		// フィルター項目となるPopertyItemの一覧を作成する
		Stream<PropertyItem> properties = view.getCondSection()
				.getElements()
				.stream()
				.filter(PropertyItem.class::isInstance)
				.map(e -> (PropertyItem) e)
				.filter(pi -> !pi.isHideDetail())
				.filter(pi -> !(pi.getEditor() instanceof BinaryPropertyEditor));

		List<CalendarFilterPropertyItem> piList = properties
				.flatMap(pi -> {
					PropertyDefinition pd = ed.getProperty(pi.getPropertyName());
					return createFilterItems(pi.getPropertyName(), pi.getEditor(), pd, () -> createFilterItem(pi, pd));
				})
				.toList();

		cfd.setCalendarFilterPropertyItemList(piList);

		EntityFilter ef = efm.get(defName);
		cfd.setEntityFilterIteList(ef != null ? ef.getItems() : null);

		return Optional.of(cfd);
	}

	/**
	 * 条件項目を生成する。
	 * ネスト項目を持つ参照項目の場合は、再帰的に展開する。
	 *
	 * @param propertyPath 項目のパス（例：a.b）
	 * @param editor 項目のエディタ
	 * @param pd 項目の定義
	 * @param selfItem 自分自身の条件項目を生成する
	 * @return 条件項目
	 */
	private Stream<CalendarFilterPropertyItem> createFilterItems(String propertyPath, PropertyEditor editor, PropertyDefinition pd,
			Supplier<CalendarFilterPropertyItem> selfItem) {

		// ネスト項目を持つ参照項目以外は、自分自身のみ
		if (!(editor instanceof ReferencePropertyEditor rpe && pd instanceof ReferenceProperty refPd)
				|| rpe.getNestProperties()
						.isEmpty()) {
			return Stream.of(selfItem.get());
		}

		// プロパティと一緒にネスト項目を条件設定の場合は自分自身を含める
		Stream<CalendarFilterPropertyItem> self = rpe.isUseNestConditionWithProperty() ? Stream.of(selfItem.get()) : Stream.empty();

		EntityDefinition ed = edm.get(refPd.getObjectDefinitionName());

		Stream<CalendarFilterPropertyItem> nests = rpe.getNestProperties()
				.stream()
				.flatMap(np -> {
					String npName = propertyPath + "." + np.getPropertyName();
					PropertyDefinition npd = ed.getProperty(np.getPropertyName());
					return createFilterItems(npName, np.getEditor(), npd, () -> createFilterItem(npName, np, npd));
				});

		return Stream.concat(self, nests);
	}

	private static CalendarFilterPropertyItem createFilterItem(PropertyItem pi, PropertyDefinition pd) {
		return createFilterItem(pi.getPropertyName(), pi.getDisplayLabel(), pi.getLocalizedDisplayLabelList(), pi.getEditor(), pd);
	}

	private static CalendarFilterPropertyItem createFilterItem(String propertyName, NestProperty np, PropertyDefinition pd) {
		return createFilterItem(propertyName, np.getDisplayLabel(), np.getLocalizedDisplayLabelList(), np.getEditor(), pd);
	}

	private static CalendarFilterPropertyItem createFilterItem(String propertyName, String displayLabel,
			List<LocalizedStringDefinition> localizedDisplayLabelList,
			PropertyEditor editor, PropertyDefinition pd) {
		CalendarFilterPropertyItem cpi = new CalendarFilterPropertyItem();
		cpi.setPropertyName(propertyName);
		cpi.setDisplayName(TemplateUtil.getMultilingualString(displayLabel, localizedDisplayLabelList, pd.getDisplayName(),
				pd.getLocalizedDisplayNameList()));
		cpi.setPropertyEditor(editor, pd);
		cpi.setPropertyType(pd.getType()
				.toString());
		return cpi;
	}

}
