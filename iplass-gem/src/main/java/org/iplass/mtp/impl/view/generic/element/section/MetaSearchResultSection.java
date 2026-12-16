/*
 * Copyright (C) 2011 DENTSU SOKEN INC. All Rights Reserved.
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

package org.iplass.mtp.impl.view.generic.element.section;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.iplass.mtp.impl.entity.EntityContext;
import org.iplass.mtp.impl.entity.EntityHandler;
import org.iplass.mtp.impl.i18n.I18nUtil;
import org.iplass.mtp.impl.i18n.MetaLocalizedString;
import org.iplass.mtp.impl.script.template.GroovyTemplate;
import org.iplass.mtp.impl.script.template.GroovyTemplateCompiler;
import org.iplass.mtp.impl.util.ObjectUtil;
import org.iplass.mtp.impl.view.generic.EntityViewRuntime;
import org.iplass.mtp.impl.view.generic.FormViewRuntime;
import org.iplass.mtp.impl.view.generic.editor.MetaPropertyEditor;
import org.iplass.mtp.impl.view.generic.editor.MetaPropertyEditor.PropertyEditorRuntime;
import org.iplass.mtp.impl.view.generic.element.MetaElement;
import org.iplass.mtp.impl.view.generic.element.property.MetaPropertyColumn;
import org.iplass.mtp.view.generic.PagingPosition;
import org.iplass.mtp.view.generic.element.Element;
import org.iplass.mtp.view.generic.element.section.SearchResultSection;
import org.iplass.mtp.view.generic.element.section.SearchResultSection.AutoHeightAdjustMode;
import org.iplass.mtp.view.generic.element.section.SearchResultSection.BulkUpdateAllCommandTransactionType;
import org.iplass.mtp.view.generic.element.section.SearchResultSection.DeleteAllCommandTransactionType;
import org.iplass.mtp.view.generic.element.section.SearchResultSection.ExclusiveControlPoint;

/**
 * 検索結果セクションのメタデータ
 * @author lis3wg
 */
public class MetaSearchResultSection extends MetaSection {

	/** シリアルバージョンUID */
	private static final long serialVersionUID = -4519634456498868653L;

	public static MetaSearchResultSection createInstance(Element element) {
		return new MetaSearchResultSection();
	}

	/** 表示行数 */
	private Integer dispRowCount;

	/** 表示TABLEの高さ */
	private int dispHeight;

	/** 検索結果TABLEの画面内スクロールを有効にするか */
	private Boolean autoHeightAdjust;

	/** 旧検索結果TABLEの高さ自動調節モード（Metadata XML 読み込み互換用） */
	@Deprecated
	private AutoHeightAdjustMode autoHeightAdjustMode;

	/** 検索結果をまとめる設定 */
	private boolean groupingData;

	/** カラム固定を許可 */
	private boolean frozenEnabled;

	/** 編集リンク非表示設定 */
	private boolean hideDetailLink;

	/** Entity権限の可能範囲条件で編集リンク表示を制御 */
	private boolean checkEntityPermissionLimitConditionOfEditLink;

	/** 削除ボタン非表示設定 */
	private boolean hideDelete;

	/** ページング非表示設定 */
	private boolean hidePaging;

	/** ページジャンプ非表示設定 */
	private boolean hidePageJump;

	/** ページリンク非表示設定 */
	private boolean hidePageLink;

	/** 件数非表示設定 */
	private boolean hideCount;

	/** ページング表示位置 */
	private PagingPosition pagingPosition;

	/** 一括更新ボタン表示設定 */
	private boolean showBulkUpdate;

	/** Bulk Viewの定義を利用*/
	private boolean useBulkView;

	/** 一括更新の排他制御起点 */
	private ExclusiveControlPoint exclusiveControlPoint = ExclusiveControlPoint.WHEN_DIALOG_OPEN;

	/** 一括更新ボタン表示ラベル */
	private String bulkUpdateDisplayLabel;

	/** 多言語設定情報 */
	private List<MetaLocalizedString> localizedBulkUpdateDisplayLabel = new ArrayList<>();

	/** 一括更新デフォルト選択項目 */
	private String bulkUpdateDefaultSelection;

	/** 親子関係の参照を物理削除するか */
	private boolean purgeCompositionedEntity;

	/** 更新時に強制的に更新処理を行う */
	private boolean forceUpadte;

	/** カスタム登録処理クラス名 */
	private String interrupterName;

	/** カスタムロード処理クラス名 */
	private String loadEntityInterrupterName;

	/** カスタム削除処理クラス名 */
	private String deleteInterrupterName;

	/** カスタム一括更新処理クラス名*/
	private String bulkUpdateInterrupterName;

	/** 要素 */
	private List<MetaElement> elements;

	/** スクリプトのキー(内部用) */
	private String scriptKey;

	/** 一括削除コミットトランザクション制御設定 */
	private DeleteAllCommandTransactionType deleteAllCommandTransactionType = DeleteAllCommandTransactionType.DIVISION;

	/** 一括更新コミットトランザクション制御設定*/
	private BulkUpdateAllCommandTransactionType bulkUpdateAllCommandTransactionType = BulkUpdateAllCommandTransactionType.DIVISION;

	/**
	 * 表示行数を取得します。
	 * @return 表示行数
	 */
	public Integer getDispRowCount() {
		return dispRowCount;
	}

	/**
	 * 表示行数を設定します。
	 * @param dispRowCount 表示行数
	 */
	public void setDispRowCount(Integer dispRowCount) {
		this.dispRowCount = dispRowCount;
	}

	/**
	 * 表示高さを取得します。
	 * @return 表示高さ
	 */
	public int getDispHeight() {
		return dispHeight;
	}

	/**
	 * 表示高さを設定します。
	 * @param dispHeight 表示高さ
	 */
	public void setDispHeight(int dispHeight) {
		this.dispHeight = dispHeight;
	}

	/**
	 * 画面内スクロール設定を取得します。旧 enum のみ保存されている場合は boolean に変換します。
	 * 
	 * @return 画面内スクロール設定（未設定の場合 null）
	 */
	public Boolean getAutoHeightAdjust() {
		if (autoHeightAdjust != null) {
			return autoHeightAdjust;
		}
		if (autoHeightAdjustMode != null) {
			return autoHeightAdjustMode == AutoHeightAdjustMode.FIT_TO_VIEWPORT;
		}
		return null;
	}

	/**
	 * 画面内スクロール設定を設定します。
	 * 
	 * @param autoHeightAdjust 画面内スクロールを有効にする場合 true
	 */
	public void setAutoHeightAdjust(Boolean autoHeightAdjust) {
		this.autoHeightAdjust = autoHeightAdjust;
	}

	/**
	 * 旧テーブル高さ自動調節モードを取得します。
	 * 
	 * @return 旧テーブル高さ自動調節モード
	 * @deprecated boolean の {@link #getAutoHeightAdjust()} を利用してください。
	 */
	@Deprecated
	public AutoHeightAdjustMode getAutoHeightAdjustMode() {
		return autoHeightAdjustMode;
	}

	/**
	 * 旧テーブル高さ自動調節モードを設定します。
	 * 
	 * @param autoHeightAdjustMode 旧テーブル高さ自動調節モード
	 * @deprecated boolean の {@link #setAutoHeightAdjust(Boolean)} を利用してください。
	 */
	@Deprecated
	public void setAutoHeightAdjustMode(AutoHeightAdjustMode autoHeightAdjustMode) {
		this.autoHeightAdjustMode = autoHeightAdjustMode;
		this.autoHeightAdjust = autoHeightAdjustMode == null
				? null
				: autoHeightAdjustMode == AutoHeightAdjustMode.FIT_TO_VIEWPORT;
	}

	/**
	 * 検索結果をまとめる設定を取得します。
	 * @return 検索結果をまとめる設定
	 */
	public boolean isGroupingData() {
		return groupingData;
	}

	/**
	 * 検索結果をまとめる設定を設定します。
	 * @param groupingData 検索結果をまとめる設定
	 */
	public void setGroupingData(boolean groupingData) {
		this.groupingData = groupingData;
	}

	/**
	 * カラム固定を許可するかを取得します。
	 * @return カラム固定を許可するか
	 */
	public boolean isFrozenEnabled() {
		return frozenEnabled;
	}

	/**
	 * カラム固定を許可するかを設定します。
	 * @param frozenEnabled カラム固定を許可するか
	 */
	public void setFrozenEnabled(boolean frozenEnabled) {
		this.frozenEnabled = frozenEnabled;
	}

	/**
	 * 編集リンク非表示設定を取得します。
	 * @return 編集リンク非表示設定
	 */
	public boolean isHideDetailLink() {
		return hideDetailLink;
	}

	/**
	 * 編集リンク非表示設定を設定します。
	 * @param hideDetailLink 編集リンク非表示設定
	 */
	public void setHideDetailLink(boolean hideDetailLink) {
		this.hideDetailLink = hideDetailLink;
	}

	/**
	 * Entity権限の可能範囲条件で編集リンク表示を制御設定を取得します。
	 * @return Entity権限の可能範囲条件で編集リンク表示を制御設定
	 */
	public boolean isCheckEntityPermissionLimitConditionOfEditLink() {
		return checkEntityPermissionLimitConditionOfEditLink;
	}

	/**
	 * Entity権限の可能範囲条件で編集リンク表示を制御設定を設定します。
	 * @param checkEntityPermissionLimitConditionOfEditLink Entity権限の可能範囲条件で編集リンク表示を制御設定
	 */
	public void setCheckEntityPermissionLimitConditionOfEditLink(boolean checkEntityPermissionLimitConditionOfEditLink) {
		this.checkEntityPermissionLimitConditionOfEditLink = checkEntityPermissionLimitConditionOfEditLink;
	}

	/**
	 * 削除ボタン非表示設定を取得します。
	 * @return 削除ボタン非表示設定
	 */
	public boolean isHideDelete() {
		return hideDelete;
	}

	/**
	 * 削除ボタン非表示設定を設定します。
	 * @param hideDelete 削除ボタン非表示設定
	 */
	public void setHideDelete(boolean hideDelete) {
		this.hideDelete = hideDelete;
	}

	/**
	 * ページング非表示設定を取得します。
	 * @return ページング非表示設定
	 */
	public boolean isHidePaging() {
		return hidePaging;
	}

	/**
	 * ページング非表示設定を設定します。
	 * @param hidePaging ページング非表示設定
	 */
	public void setHidePaging(boolean hidePaging) {
		this.hidePaging = hidePaging;
	}

	/**
	 * ページジャンプ非表示設定を取得します。
	 * @return ページジャンプ非表示設定
	 */
	public boolean isHidePageJump() {
		return hidePageJump;
	}

	/**
	 * ページジャンプ非表示設定を設定します。
	 * @param hidePageJump ページジャンプ非表示設定
	 */
	public void setHidePageJump(boolean hidePageJump) {
		this.hidePageJump = hidePageJump;
	}

	/**
	 * ページリンク非表示設定を取得します。
	 * @return ページリンク非表示設定
	 */
	public boolean isHidePageLink() {
		return hidePageLink;
	}

	/**
	 * ページリンク非表示設定を設定します。
	 * @param hidePageLink ページリンク非表示設定
	 */
	public void setHidePageLink(boolean hidePageLink) {
		this.hidePageLink = hidePageLink;
	}

	/**
	 * 件数非表示設定を取得します。
	 * @return 件数非表示設定
	 */
	public boolean isHideCount() {
		return hideCount;
	}

	/**
	 * 件数非表示設定を設定します。
	 * @param hideCount 件数非表示設定
	 */
	public void setHideCount(boolean hideCount) {
		this.hideCount = hideCount;
	}

	/**
	 * ページング表示位置を取得します。
	 * @return ページング表示位置
	 */
	public PagingPosition getPagingPosition() {
		return pagingPosition;
	}

	/**
	 * ページング表示位置を設定します。
	 * @param pagingPosition ページング表示位置
	 */
	public void setPagingPosition(PagingPosition pagingPosition) {
		this.pagingPosition = pagingPosition;
	}

	/**
	 * 一括更新ボタン表示設定を取得します。
	 * @return 一括更新ボタン表示設定
	 */
	public boolean isShowBulkUpdate() {
		return showBulkUpdate;
	}

	/**
	 * 一括更新ボタン表示設定を設定します。
	 * @param showBulkUpdate 一括更新ボタン表示設定
	 */
	public void setShowBulkUpdate(boolean showBulkUpdate) {
		this.showBulkUpdate = showBulkUpdate;
	}

	/**
	 * Bulk Viewの定義を利用を取得します。
	 * @return Bulk Viewの定義を利用
	 */
	public boolean isUseBulkView() {
		return useBulkView;
	}

	/**
	 * Bulk Viewの定義を利用を設定します。
	 * @param useBulkView Bulk Viewの定義を利用
	 */
	public void setUseBulkView(boolean useBulkView) {
		this.useBulkView = useBulkView;
	}

	/**
	 * 一括更新の排他制御起点を取得します。
	 * @return 一括更新の排他制御起点
	 */
	public ExclusiveControlPoint isExclusiveControlPoint() {
		return exclusiveControlPoint;
	}

	/**
	 * 一括更新の排他制御起点を設定します。
	 * @param exclusiveControlPoint 一括更新の排他制御起点
	 */
	public void setExclusiveControlPoint(ExclusiveControlPoint exclusiveControlPoint) {
		this.exclusiveControlPoint = exclusiveControlPoint;
	}

	/**
	 * 一括更新ボタン表示ラベルを取得します。
	 * @return 一括更新ボタン表示ラベル
	 */
	public String getBulkUpdateDisplayLabel() {
		return bulkUpdateDisplayLabel;
	}

	/**
	 * 一括更新ボタン表示ラベルを設定します。
	 * @param bulkUpdateDisplayLabel 一括更新ボタン表示ラベル
	 */
	public void setBulkUpdateDisplayLabel(String bulkUpdateDisplayLabel) {
		this.bulkUpdateDisplayLabel = bulkUpdateDisplayLabel;
	}

	/**
	 * 多言語設定情報を取得します。
	 * @return 多言語設定情報
	 */
	public List<MetaLocalizedString> getLocalizedBulkUpdateDisplayLabel() {
		return localizedBulkUpdateDisplayLabel;
	}

	/**
	 * 多言語設定情報を設定します。
	 * @param localizedBulkUpdateDisplayLabel 多言語設定情報
	 */
	public void setLocalizedBulkUpdateDisplayLabel(List<MetaLocalizedString> localizedBulkUpdateDisplayLabel) {
		this.localizedBulkUpdateDisplayLabel = localizedBulkUpdateDisplayLabel;
	}

	/**
	 * 一括更新デフォルト選択項目を取得します。
	 * @return 一括更新デフォルト選択項目
	 */
	public String getBulkUpdateDefaultSelection() {
		return bulkUpdateDefaultSelection;
	}

	/**
	 * 一括更新デフォルト選択項目を設定します。
	 * @param bulkUpdateDefaultSelection 一括更新デフォルト選択項目
	 */
	public void setBulkUpdateDefaultSelection(String bulkUpdateDefaultSelection) {
		this.bulkUpdateDefaultSelection = bulkUpdateDefaultSelection;
	}

	/**
	 * 親子関係の参照を物理削除するか を取得します。
	 * @return 親子関係の参照を物理削除するか
	 */
	public boolean isPurgeCompositionedEntity() {
		return purgeCompositionedEntity;
	}

	/**
	 * 親子関係の参照を物理削除するかを設定します。
	 * @param purgeCompositionedEntity 親子関係の参照を物理削除するか
	 */
	public void setPurgeCompositionedEntity(boolean purgeCompositionedEntity) {
		this.purgeCompositionedEntity = purgeCompositionedEntity;
	}

	/**
	 * 更新時に強制的に更新処理を行うを取得します。
	 * @return 更新時に強制的に更新処理を行う
	 */
	public boolean isForceUpadte() {
		return forceUpadte;
	}

	/**
	 * 更新時に強制的に更新処理を行うを設定します。
	 * @param forceUpadte 更新時に強制的に更新処理を行う
	 */
	public void setForceUpadte(boolean forceUpadte) {
		this.forceUpadte = forceUpadte;
	}

	/**
	 * カスタム登録処理クラス名を取得します。
	 * @return カスタム登録処理クラス名
	 */
	public String getInterrupterName() {
		return interrupterName;
	}

	/**
	 * カスタム登録処理クラス名を設定します。
	 * @param interrupterName カスタム登録処理クラス名
	 */
	public void setInterrupterName(String interrupterName) {
		this.interrupterName = interrupterName;
	}

	/**
	 * カスタムロード処理クラス名を取得します。
	 * @return カスタムロード処理クラス名
	 */
	public String getLoadEntityInterrupterName() {
		return loadEntityInterrupterName;
	}

	/**
	 * カスタムロード処理クラス名を設定します。
	 * @param loadEntityInterrupterName カスタムロード処理クラス名
	 */
	public void setLoadEntityInterrupterName(String loadEntityInterrupterName) {
		this.loadEntityInterrupterName = loadEntityInterrupterName;
	}

	/**
	 * カスタム削除処理クラス名を取得します。
	 * @return カスタム削除処理クラス名
	 */
	public String getDeleteInterrupterName() {
		return deleteInterrupterName;
	}

	/**
	 * カスタム削除処理クラス名を設定します。
	 * @param deleteInterrupterName カスタム削除処理クラス名
	 */
	public void setDeleteInterrupterName(String deleteInterrupterName) {
		this.deleteInterrupterName = deleteInterrupterName;
	}

	/**
	 * カスタム一括更新処理クラス名を取得します。
	 * @return カスタム一括更新処理クラス名
	 */
	public String getBulkUpdateInterrupterName() {
		return bulkUpdateInterrupterName;
	}

	/**
	 * カスタム一括更新処理クラス名を設定します。
	 * @param bulkUpdateInterrupterName カスタム一括更新処理クラス名
	 */
	public void setBulkUpdateInterrupterName(String bulkUpdateInterrupterName) {
		this.bulkUpdateInterrupterName = bulkUpdateInterrupterName;
	}

	/**
	 * 一括削除のトランザクションタイプを取る
	 * @return トランザクションタイプ
	 */
	public DeleteAllCommandTransactionType getDeleteAllCommandTransactionType() {
		return deleteAllCommandTransactionType;
	}

	/**
	 * 一括削除のトランザクションタイプを設定
	 * @param トランザクションタイプ
	 */
	public void setDeleteAllCommandTransactionType(DeleteAllCommandTransactionType deleteAllCommandTransactionType) {
		this.deleteAllCommandTransactionType = deleteAllCommandTransactionType;
	}

	/**
	 * 一括更新のトランザクションタイプを取る
	 * @return　トランザクションタイプ
	 */
	public BulkUpdateAllCommandTransactionType getBulkUpdateAllCommandTransactionType() {
		return bulkUpdateAllCommandTransactionType;
	}

	/**
	 * 一括更新のトランザクションタイプを設定
	 * @param トランザクションタイプ
	 */
	public void setBulkUpdateAllCommandTransactionType(
			BulkUpdateAllCommandTransactionType bulkUpdateAllCommandTransactionType) {
		this.bulkUpdateAllCommandTransactionType = bulkUpdateAllCommandTransactionType;
	}

	/**
	 * 要素を取得します。
	 * @return 要素
	 */
	public List<MetaElement> getElements() {
		if (elements == null)
			elements = new ArrayList<>();
		return elements;
	}

	/**
	 * 要素を設定します。
	 * @param elements 要素
	 */
	public void setElements(List<MetaElement> elements) {
		this.elements = elements;
	}

	/**
	 * 要素を追加。
	 * @param element 要素
	 */
	public void addElement(MetaElement element) {
		getElements().add(element);
	}

	@Override
	public MetaSearchResultSection copy() {
		return ObjectUtil.deepCopy(this);
	}

	@Override
	public void applyConfig(Element element, String definitionId) {
		super.fillFrom(element, definitionId);

		SearchResultSection section = (SearchResultSection) element;
		this.dispRowCount = section.getDispRowCount();
		this.dispHeight = section.getDispHeight();
		this.autoHeightAdjust = section.getAutoHeightAdjust();
		// 新しい boolean を保存し、旧 enum は再保存時に段階的に除去します。
		this.autoHeightAdjustMode = null;
		this.groupingData = section.isGroupingData();
		this.frozenEnabled = section.isFrozenEnabled();
		this.hideDetailLink = section.isHideDetailLink();
		this.checkEntityPermissionLimitConditionOfEditLink = section.isCheckEntityPermissionLimitConditionOfEditLink();
		this.hideDelete = section.isHideDelete();
		this.hidePaging = section.isHidePaging();
		this.hidePageJump = section.isHidePageJump();
		this.hidePageLink = section.isHidePageLink();
		this.hideCount = section.isHideCount();
		this.pagingPosition = section.getPagingPosition();
		this.showBulkUpdate = section.isShowBulkUpdate();
		this.exclusiveControlPoint = section.getExclusiveControlPoint();
		this.useBulkView = section.isUseBulkView();
		this.bulkUpdateDisplayLabel = section.getBulkUpdateDisplayLabel();
		this.localizedBulkUpdateDisplayLabel = I18nUtil.toMeta(section.getLocalizedBulkUpdateDisplayLabel());
		this.bulkUpdateDefaultSelection = section.getBulkUpdateDefaultSelection();
		this.purgeCompositionedEntity = section.isPurgeCompositionedEntity();
		this.forceUpadte = section.isForceUpadte();
		this.interrupterName = section.getInterrupterName();
		this.loadEntityInterrupterName = section.getLoadEntityInterrupterName();
		this.deleteInterrupterName = section.getDeleteInterrupterName();
		this.bulkUpdateInterrupterName = section.getBulkUpdateInterrupterName();
		this.deleteAllCommandTransactionType = section.getDeleteAllCommandTransactionType();
		this.bulkUpdateAllCommandTransactionType = section.getBulkUpdateAllCommandTransactionType();
		// 仮想プロパティ追加によりMetaPropertyからMetaElementへフィールドを変更
//		if (section.getProperties().size() > 0) {
//			for (PropertyColumn col : section.getProperties()) {
//				MetaPropertyColumn p = new MetaPropertyColumn();
//				p.applyConfig(col, definitionId);
//				if (p.getPropertyId() != null) this.addProperty(p);
//			}
//		}
		if (section.getElements()
				.size() > 0) {
			for (Element elem : section.getElements()) {
				MetaElement e = MetaElement.createInstance(elem);
				e.applyConfig(elem, definitionId);
				this.addElement(e);
			}
		}
	}

	@Override
	public Element currentConfig(String definitionId) {
		SearchResultSection section = new SearchResultSection();
		super.fillTo(section, definitionId);

		section.setScriptKey(scriptKey);
		section.setDispRowCount(this.dispRowCount);
		section.setDispHeight(this.dispHeight);
		// 明示的な旧値が存在する場合のみ旧 API/Definition XML 向けに保持します。
		section.setAutoHeightAdjustMode(autoHeightAdjustMode);
		// 未設定は null のまま返し、グローバル設定の継承状態を保持します。
		section.setAutoHeightAdjust(getAutoHeightAdjust());
		section.setGroupingData(this.isGroupingData());
		section.setFrozenEnabled(this.frozenEnabled);
		section.setHideDetailLink(hideDetailLink);
		section.setCheckEntityPermissionLimitConditionOfEditLink(checkEntityPermissionLimitConditionOfEditLink);
		section.setHideDelete(hideDelete);
		section.setHidePaging(hidePaging);
		section.setHidePageJump(this.hidePageJump);
		section.setHidePageLink(this.hidePageLink);
		section.setHideCount(this.hideCount);
		section.setPagingPosition(pagingPosition);
		section.setShowBulkUpdate(this.showBulkUpdate);
		section.setExclusiveControlPoint(this.exclusiveControlPoint);
		section.setUseBulkView(this.useBulkView);
		section.setBulkUpdateDisplayLabel(this.bulkUpdateDisplayLabel);
		section.setLocalizedBulkUpdateDisplayLabel(I18nUtil.toDef(this.localizedBulkUpdateDisplayLabel));
		section.setBulkUpdateDefaultSelection(this.bulkUpdateDefaultSelection);
		section.setPurgeCompositionedEntity(this.isPurgeCompositionedEntity());
		section.setForceUpadte(this.forceUpadte);
		section.setInterrupterName(this.interrupterName);
		section.setLoadEntityInterrupterName(this.loadEntityInterrupterName);
		section.setDeleteInterrupterName(this.deleteInterrupterName);
		section.setBulkUpdateInterrupterName(this.bulkUpdateInterrupterName);
		section.setBulkUpdateAllCommandTransactionType(this.bulkUpdateAllCommandTransactionType);
		section.setDeleteAllCommandTransactionType(this.deleteAllCommandTransactionType);

		if (this.getElements()
				.size() > 0) {
			for (MetaElement elem : this.getElements()) {
				Element e = elem.currentConfig(definitionId);
				//プロパティが無効な場合など、生成できない場合は追加しない
				if (e != null) {
					section.addElement(e);
				}
			}
		}
		return section;
	}

	@Override
	public SearchResultSectionRuntime createRuntime(EntityViewRuntime entityView, FormViewRuntime formView) {
		return new SearchResultSectionRuntime(this, entityView, formView);
	}

	/**
	 * ランタイム
	 */
	public class SearchResultSectionRuntime extends SectionRuntime {

		/**
		 * コンストラクタ
		 * @param metadata メタデータ
		 * @param entityView 画面定義
		 */
		public SearchResultSectionRuntime(MetaSearchResultSection metadata, EntityViewRuntime entityView, FormViewRuntime formView) {
			super(metadata, entityView);

			EntityContext context = EntityContext.getCurrentContext();
			EntityHandler eh = context.getHandlerById(entityView.getMetaData()
					.getDefinitionId());

			Map<String, GroovyTemplate> customStyleMap = new HashMap<>();
			List<MetaPropertyColumn> properties = metadata.getElements()
					.stream()
					.filter(e -> e instanceof MetaPropertyColumn)
					.map(e -> (MetaPropertyColumn) e)
					.collect(Collectors.toList());

			for (MetaPropertyColumn column : properties) {
				column.createRuntime(entityView, formView);

				MetaPropertyEditor editor = column.getEditor();
				if (editor != null) {
					PropertyEditorRuntime runtime = (PropertyEditorRuntime) editor.createRuntime(entityView, formView, column, context, eh);
					customStyleMap.put(editor.getOutputCustomStyleScriptKey(), runtime.getOutputCustomStyleScript());
				}
			}
			//Script用のKEYを設定
			metadata.scriptKey = "SearchResultSection_Style_" + GroovyTemplateCompiler.randomName()
					.replace("-", "_");

			//EntityViewに登録
			entityView.addCustomStyle(scriptKey, customStyleMap);
		}

		@Override
		public MetaSearchResultSection getMetaData() {
			return (MetaSearchResultSection) super.getMetaData();
		}
	}

}
