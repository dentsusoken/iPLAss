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

package org.iplass.mtp.view.generic.element.section;

import java.util.ArrayList;
import java.util.List;

import org.iplass.adminconsole.annotation.MultiLang;
import org.iplass.adminconsole.view.annotation.IgnoreField;
import org.iplass.adminconsole.view.annotation.InputType;
import org.iplass.adminconsole.view.annotation.MetaFieldInfo;
import org.iplass.mtp.definition.LocalizedStringDefinition;
import org.iplass.mtp.view.generic.Jsp;
import org.iplass.mtp.view.generic.Jsps;
import org.iplass.mtp.view.generic.PagingPosition;
import org.iplass.mtp.view.generic.ViewConst;
import org.iplass.mtp.view.generic.element.Element;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;

/**
 * 検索結果を保持するセクション
 * @author lis3wg
 */
@XmlAccessorType(XmlAccessType.FIELD)
@Jsps({
		@Jsp(path = "/jsp/gem/generic/element/section/SearchResultSection.jsp", key = ViewConst.DESIGN_TYPE_GEM)
})
@IgnoreField({ "dispFlag", "displayScript", "autoHeightAdjustMode" })
public class SearchResultSection extends Section {

	/** シリアルバージョンUID */
	private static final long serialVersionUID = -700624023196624864L;

	/** 一括更新の排他制御起点 */
	@XmlType(namespace = "http://mtp.iplass.org/xml/definition/view/generic")
	public enum ExclusiveControlPoint {

		/** 更新ダイアログが開く時 */
		WHEN_DIALOG_OPEN,

		/** 検索実行時 */
		WHEN_SEARCH
	}

	/**
	 * 検索結果TABLEの高さ自動調節モード（旧設定）
	 * @deprecated boolean の autoHeightAdjust を利用してください。
	 */
	@Deprecated
	@XmlType(namespace = "http://mtp.iplass.org/xml/definition/view/generic")
	public enum AutoHeightAdjustMode {

		/** 検索結果の表示件数に応じて調節（既定・既存挙動） */
		FIT_TO_ROW_COUNT,

		/** 画面内にテーブル全体が表示されるよう調節 */
		FIT_TO_VIEWPORT
	}

	/** 一括削除コミットトランザクション制御設定 */
	@XmlType(namespace = "http://mtp.iplass.org/xml/definition/view/generic")
	public enum DeleteAllCommandTransactionType {
		ONCE, DIVISION
	}

	/** 一括更新コミットトランザクション制御設定 */
	@XmlType(namespace = "http://mtp.iplass.org/xml/definition/view/generic")
	public enum BulkUpdateAllCommandTransactionType {
		ONCE, DIVISION
	}

	/** 要素 */
	private List<Element> elements;

	/** 検索結果の表示行数 */
	@MetaFieldInfo(
			displayName = "検索結果の表示件数",
			displayNameKey = "generic_element_section_SearchResultSection_dispRowCountDisplayNameKey",
			inputType = InputType.NUMBER,
			rangeCheck = true,
			minRange = 0,
			displayOrder = 200,
			description = "検索結果の一覧に表示する件数を指定します。",
			descriptionKey = "generic_element_section_SearchResultSection_dispRowCountDescriptionKey"
	)
	private Integer dispRowCount;

	@MetaFieldInfo(
			displayName = "検索結果TABLEの高さ",
			displayNameKey = "generic_element_section_SearchResultSection_dispHeightDisplayNameKey",
			inputType = InputType.NUMBER,
			rangeCheck = true,
			minRange = 0,
			displayOrder = 205,
			description = "検索結果の高さを指定します。<br>" +
					"0を指定した場合、高さを自動とします。",
			descriptionKey = "generic_element_section_SearchResultSection_dispHeightDescriptionKey"
	)
	private int dispHeight;

	/** 画面内スクロールを有効にするか（「検索結果TABLEの高さ」が 0 の場合のみ有効） */
	@MetaFieldInfo(
			displayName = "検索結果TABLEの画面内スクロールを有効化",
			displayNameKey = "generic_element_section_SearchResultSection_autoHeightAdjustDisplayNameKey",
			inputType = InputType.CHECKBOX,
			nullable = true,
			displayOrder = 206,
			description = "「サービス設定を継承」を選択するとサービス設定の値を使用します。「有効」の場合、「検索結果TABLEの高さ」が 0 のとき画面内に表示できる高さを上限として自動調節し、検索結果が少ない場合は内容に合わせ、多い場合はテーブル内で縦スクロールします。「無効」の場合は検索結果に合わせて高さを調節します。",
			descriptionKey = "generic_element_section_SearchResultSection_autoHeightAdjustDescriptionKey"
	)
	private Boolean autoHeightAdjust;

	/** 旧テーブル高さ自動調節モード（Metadata XML 読み込み互換用） */
	@Deprecated
	private AutoHeightAdjustMode autoHeightAdjustMode;

	/** 検索結果をまとめる */
	@MetaFieldInfo(
			displayName = "検索結果をまとめる設定",
			displayNameKey = "generic_element_section_SearchResultSection_groupingDataDisplayNameKey",
			inputType = InputType.CHECKBOX,
			displayOrder = 210,
			description = "検索結果をまとめて表示します。<br>" +
					"OIDとVersionが同じであるレコードをまとめます。",
			descriptionKey = "generic_element_section_SearchResultSection_groupingDataDescriptionKey"
	)
	private boolean groupingData;

	/** カラム固定を許可 */
	@MetaFieldInfo(
			displayName = "固定指定を許可",
			displayNameKey = "generic_element_section_SearchResultSection_frozenEnabledDisplayNameKey",
			inputType = InputType.CHECKBOX,
			displayOrder = 211,
			description = "検索結果一覧でのカラム固定を許可します。<br>" +
					"許可した場合はシステム列(選択欄・詳細リンク等)を除くすべての列にピンが表示され、ピンを押した列とその左側の列がすべて固定されます(固定の基準となるのは1列のみ)。<br>" +
					"初期表示で固定する列は、各列の「列を固定」設定で指定します(複数指定時は最も右側の列が基準)。<br>" +
					"許可しない場合(既定)はピンも固定も一切機能しません。",
			descriptionKey = "generic_element_section_SearchResultSection_frozenEnabledDescriptionKey"
	)
	private boolean frozenEnabled;

	/** 編集リンク非表示設定 */
	@MetaFieldInfo(
			displayName = "編集リンク非表示設定",
			displayNameKey = "generic_element_section_SearchResultSection_hideDetailLinkDisplayNameKey",
			inputType = InputType.CHECKBOX,
			displayOrder = 215,
			description = "検索結果の編集リンクを非表示にします。",
			descriptionKey = "generic_element_section_SearchResultSection_hideDetailLinkDescriptionKey"
	)
	private boolean hideDetailLink;

	/** Entity権限の可能範囲条件で編集リンク表示を制御 */
	@MetaFieldInfo(
			displayName = "Entity権限の可能範囲条件で編集リンク表示を制御",
			displayNameKey = "generic_element_section_SearchResultSection_checkEntityPermissionLimitConditionOfEditLinkDisplayNameKey",
			inputType = InputType.CHECKBOX,
			displayOrder = 220,
			description = "レコード単位でEntity権限の可能範囲条件をチェックし編集リンクの表示を制御します。",
			descriptionKey = "generic_element_section_SearchResultSection_checkEntityPermissionLimitConditionOfEditLinkDescriptionKey"
	)
	private boolean checkEntityPermissionLimitConditionOfEditLink;

	/** 削除ボタン非表示設定 */
	@MetaFieldInfo(
			displayName = "削除ボタン非表示設定",
			displayNameKey = "generic_element_section_SearchResultSection_hideDeleteDisplayNameKey",
			inputType = InputType.CHECKBOX,
			displayOrder = 225,
			description = "削除ボタンと検索結果のチェックボックスを非表示にします。",
			descriptionKey = "generic_element_section_SearchResultSection_hideDeleteDescriptionKey"
	)
	private boolean hideDelete;

	/** ページング非表示設定 */
	@MetaFieldInfo(
			displayName = "ページング非表示設定",
			displayNameKey = "generic_element_section_SearchResultSection_hidePagingDisplayNameKey",
			inputType = InputType.CHECKBOX,
			displayOrder = 230,
			description = "参照の一覧のページングを非表示にします。<br>" +
					"非表示にした場合はページングが行えないため、対象データを全件取得します。",
			descriptionKey = "generic_element_section_SearchResultSection_hidePagingDescriptionKey"
	)
	private boolean hidePaging;

	/** 件数非表示設定 */
	@MetaFieldInfo(
			displayName = "件数非表示設定",
			displayNameKey = "generic_element_section_SearchResultSection_hideCountDisplayNameKey",
			inputType = InputType.CHECKBOX,
			displayOrder = 235,
			description = "検索結果のページングで件数を非表示にします。<br>" +
					"非表示にした場合、全件数はカウントされません。<br>" +
					"また、ページジャンプ、ページリンクも非表示になります。",
			descriptionKey = "generic_element_section_SearchResultSection_hideCountDescriptionKey"
	)
	private boolean hideCount;

	/** ページジャンプ非表示設定 */
	@MetaFieldInfo(
			displayName = "ページジャンプ非表示設定",
			displayNameKey = "generic_element_section_SearchResultSection_hidePageJumpDisplayNameKey",
			inputType = InputType.CHECKBOX,
			displayOrder = 240,
			description = "検索結果のページングでページジャンプを非表示にします。",
			descriptionKey = "generic_element_section_SearchResultSection_hidePageJumpDescriptionKey"
	)
	private boolean hidePageJump;

	/** ページリンク非表示設定 */
	@MetaFieldInfo(
			displayName = "ページリンク非表示設定",
			displayNameKey = "generic_element_section_SearchResultSection_hidePageLinkDisplayNameKey",
			inputType = InputType.CHECKBOX,
			displayOrder = 245,
			description = "検索結果のページングでページリンクを非表示にします。",
			descriptionKey = "generic_element_section_SearchResultSection_hidePageLinkDescriptionKey"
	)
	private boolean hidePageLink;

	/** ページング表示位置 */
	@MetaFieldInfo(
			displayName = "ページング表示位置",
			displayNameKey = "generic_element_section_SearchResultSection_pagingPositionDisplayNameKey",
			inputType = InputType.ENUM,
			enumClass = PagingPosition.class,
			displayOrder = 250,
			description = "ページングの表示位置を指定します。<br>" +
					"<b>BOTH   :</b> グリッドの上下<br>" +
					"<b>TOP    :</b> グリッドの上部<br>" +
					"<b>BOTTOM :</b> グリッドの下部<br>",
			descriptionKey = "generic_element_section_SearchResultSection_pagingPositionDescriptionKey"
	)
	private PagingPosition pagingPosition;

	/** 一括更新ボタン表示設定 */
	@MetaFieldInfo(
			displayName = "一括更新ボタン表示設定",
			displayNameKey = "generic_element_section_SearchResultSection_showBulkUpdateDisplayNameKey",
			inputType = InputType.CHECKBOX,
			displayOrder = 255,
			description = "一括更新ボタンを表示にします。",
			descriptionKey = "generic_element_section_SearchResultSection_showBulkUpdateDescriptionKey"
	)
	private boolean showBulkUpdate;

	@MetaFieldInfo(
			displayName = "Bulk Viewの定義を利用",
			displayNameKey = "generic_element_section_SearchResultSection_useBulkViewDisplayNameKey",
			inputType = InputType.CHECKBOX,
			displayOrder = 260,
			description = "Bulk Viewの定義を利用します。",
			descriptionKey = "generic_element_section_SearchResultSection_useBulkViewDescriptionKey"
	)
	private boolean useBulkView;

	@MetaFieldInfo(
			displayName = "一括更新の排他制御起点",
			displayNameKey = "generic_element_section_SearchResultSection_exclusiveControlPointDisplayNameKey",
			inputType = InputType.ENUM,
			enumClass = ExclusiveControlPoint.class,
			displayOrder = 265,
			description = "一括更新の排他制御起点。<br>" +
					"<b>WHEN_DIALOG_OPEN :</b> 更新ダイアログが開く時<br>" +
					"<b>WHEN_SEARCH      :</b> 検索実行時<br>",
			descriptionKey = "generic_element_section_SearchResultSection_exclusiveControlPointDescriptionKey"
	)
	private ExclusiveControlPoint exclusiveControlPoint = ExclusiveControlPoint.WHEN_DIALOG_OPEN;

	/** 一括更新ボタン表示ラベル */
	@MetaFieldInfo(
			displayName = "一括更新ボタン表示ラベル",
			displayNameKey = "generic_element_section_SearchResultSection_bulkUpdateDisplayLabelDisplayNameKey",
			description = "一括更新ボタンに表示されるラベルを設定します。",
			descriptionKey = "generic_element_section_SearchResultSection_bulkUpdateDisplayLabelDescriptionKey",
			inputType = InputType.MULTI_LANG,
			multiLangField = "localizedBulkUpdateDisplayLabel",
			displayOrder = 270
	)
	@MultiLang(
			multiLangGetter = "getLocalizedBulkUpdateDisplayLabel",
			multiLangSetter = "setLocalizedBulkUpdateDisplayLabel"
	)
	private String bulkUpdateDisplayLabel;

	/** 多言語設定情報 */
	@MetaFieldInfo(
			displayName = "多言語設定",
			displayNameKey = "generic_element_section_SearchResultSection_localizedBulkUpdateDisplayLabelDisplayNameKey",
			inputType = InputType.MULTI_LANG_LIST,
			displayOrder = 275
	)
	private List<LocalizedStringDefinition> localizedBulkUpdateDisplayLabel;

	/** 一括更新デフォルト選択項目 */
	@MetaFieldInfo(
			displayName = "一括更新デフォルト選択項目",
			displayNameKey = "generic_element_section_SearchResultSection_bulkUpdateDefaultSelectionDisplayNameKey",
			inputType = InputType.PROPERTY,
			displayOrder = 280,
			description = "<b>一括更新デフォルト選択項目</b><br>" +
					"BulkViewレイアウト定義を利用しない場合、デフォルト選択項目を指定します。",
			descriptionKey = "generic_element_section_SearchResultSection_bulkUpdateDefaultSelectionDescriptionKey"
	)
	private String bulkUpdateDefaultSelection;

	/** 親子関係の参照を物理削除するか */
	@MetaFieldInfo(
			displayName = "親子関係の参照を物理削除するか",
			displayNameKey = "generic_element_section_SearchResultSection_purgeCompositionedEntityDisplayNameKey",
			inputType = InputType.CHECKBOX,
			displayOrder = 1000,
			description = "親子関係の参照を物理削除するかを設定します",
			descriptionKey = "generic_element_section_SearchResultSection_purgeCompositionedEntityDescriptionKey"
	)
	private boolean purgeCompositionedEntity;

	/** 更新時に強制的に更新処理を行う */
	@MetaFieldInfo(
			displayName = "更新時に強制的に更新処理を行う",
			displayNameKey = "generic_element_section_SearchResultSection_forceUpadteDisplayNameKey",
			inputType = InputType.CHECKBOX,
			displayOrder = 1010,
			description = "変更項目が一つもなくとも、強制的に更新処理（更新日時、更新者が更新される）を行います。",
			descriptionKey = "generic_element_section_SearchResultSection_forceUpadteDescriptionKey"
	)
	private boolean forceUpadte;

	/** カスタム登録処理クラス名 */
	@MetaFieldInfo(
			displayName = "カスタム登録処理クラス名",
			displayNameKey = "generic_element_section_SearchResultSection_interrupterNameDisplayNameKey",
			displayOrder = 1020,
			description = "データ登録時に行うカスタム登録処理のクラス名を指定します。<br>" +
					"RegistrationInterrupterインターフェースを実装するクラスを指定してください。",

			descriptionKey = "generic_element_section_SearchResultSection_interrupterNameDescriptionKey"
	)
	private String interrupterName;

	/** カスタムロード処理クラス名 */
	@MetaFieldInfo(
			displayName = "カスタムロード処理クラス名",
			displayNameKey = "generic_element_section_SearchResultSection_loadEntityInterrupterNameDisplayNameKey",
			displayOrder = 1030,
			description = "Entityロード処理実行前にロード用のオプションをカスタマイズするためのクラス名を指定します。<br>" +
					"LoadEntityInterrupterインターフェースを実装するクラスを指定してください。",

			descriptionKey = "generic_element_section_SearchResultSection_loadEntityInterrupterNameDescriptionKey"
	)
	private String loadEntityInterrupterName;

	/** 一括削除コミットトランザクション制御設定 */
	@MetaFieldInfo(
			displayName = "一括削除コミットトランザクション制御設定",
			displayNameKey = "generic_element_section_SearchResultSection_deleteAllCommandTransactionTypeDisplayNameKey",
			inputType = InputType.ENUM,
			enumClass = DeleteAllCommandTransactionType.class,
			displayOrder = 1040,
			description = "一括削除時に、全部一斉で処理するか、設定した件数で分けて処理かを指定します。",
			descriptionKey = "generic_element_section_SearchConditionSection_deleteAllCommandTransactionTypeDescriptionKey"
	)
	private DeleteAllCommandTransactionType deleteAllCommandTransactionType = DeleteAllCommandTransactionType.DIVISION;

	/** カスタム削除処理クラス名 */
	@MetaFieldInfo(
			displayName = "カスタム削除処理クラス名",
			displayNameKey = "generic_element_section_SearchResultSection_deleteInterrupterNameDisplayNameKey",
			displayOrder = 1045,
			description = "データ削除時に行うカスタム削除処理のクラス名を指定します。<br>" +
					"BulkOperationInterrupterインターフェースを実装するクラスを指定してください。",

			descriptionKey = "generic_element_section_SearchResultSection_deleteInterrupterNameDescriptionKey"
	)
	private String deleteInterrupterName;

	/** 一括更新コミットトランザクション制御設定 */
	@MetaFieldInfo(
			displayName = "一括更新コミットトランザクション制御設定",
			displayNameKey = "generic_element_section_SearchResultSection_bulkUpdateAllCommandTransactionTypeDisplayNameKey",
			inputType = InputType.ENUM,
			enumClass = BulkUpdateAllCommandTransactionType.class,
			displayOrder = 1050,
			description = "一括更新時に、全部一斉で処理するか、設定した件数で分けて処理かを指定します。",
			descriptionKey = "generic_element_section_SearchConditionSection_bulkUpdateAllCommandTransactionTypeDescriptionKey"
	)
	private BulkUpdateAllCommandTransactionType bulkUpdateAllCommandTransactionType = BulkUpdateAllCommandTransactionType.DIVISION;

	/** カスタム一括更新処理クラス名 */
	@MetaFieldInfo(
			displayName = "カスタム一括更新処理クラス名",
			displayNameKey = "generic_element_section_SearchResultSection_bulkUpdateInterrupterNameDisplayNameKey",
			displayOrder = 1055,
			description = "データ一括更新時に行うカスタム更新処理のクラス名を指定します。<br>" +
					"BulkOperationInterrupterインターフェースを実装するクラスを指定してください。",

			descriptionKey = "generic_element_section_SearchResultSection_bulkUpdateInterrupterNameDescriptionKey"
	)
	private String bulkUpdateInterrupterName;

	/** カスタムスタイルキー */
	private String scriptKey;

	/**
	 * デフォルトコンストラクタ
	 */
	public SearchResultSection() {
	}

	/**
	 * 要素を取得します。
	 * @return 要素
	 */
	public List<Element> getElements() {
		if (elements == null)
			elements = new ArrayList<>();
		return elements;
	}

	/**
	 * 要素を設定します。
	 * @param elements 要素
	 */
	public void setElements(List<Element> elements) {
		this.elements = elements;
	}

	/**
	 * 要素を追加します。
	 * @param val プロパティ情報
	 */
	public void addElement(Element val) {
		getElements().add(val);
	}

	@Override
	public boolean isShowLink() {
		return false;
	}

	/**
	 * 検索結果の表示行数を取得します。
	 * @return 検索結果の表示行数
	 */
	public Integer getDispRowCount() {
		return dispRowCount;
	}

	/**
	 * 検索結果の表示行数を設定します。
	 * @param dispRowCount 検索結果の表示行数
	 */
	public void setDispRowCount(Integer dispRowCount) {
		this.dispRowCount = dispRowCount;
	}

	/**
	 * 検索結果の高さを取得します。
	 * @return 検索結果の高さ
	 */
	public int getDispHeight() {
		return dispHeight;
	}

	/**
	 * 検索結果の高さを設定します。
	 * @param dispHeight 検索結果の高さ
	 */
	public void setDispHeight(int dispHeight) {
		this.dispHeight = dispHeight;
	}

	/**
	 * 画面内スクロールを有効にするかを取得します。
	 * 旧 enum の値しか設定されていない場合は、その値を boolean に変換します。
	 * @return 画面内スクロールを有効にする場合 true、無効または未設定の場合 false または null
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
	 * 画面内スクロールを有効にするかを設定します。
	 * @param autoHeightAdjust 画面内スクロールを有効にする場合 true
	 */
	public void setAutoHeightAdjust(Boolean autoHeightAdjust) {
		this.autoHeightAdjust = autoHeightAdjust;
	}

	/**
	 * 旧テーブル高さ自動調節モードを取得します。
	 * @return 旧テーブル高さ自動調節モード（未設定の場合 null）
	 * @deprecated boolean の {@link #getAutoHeightAdjust()} を利用してください。
	 */
	@Deprecated
	public AutoHeightAdjustMode getAutoHeightAdjustMode() {
		return autoHeightAdjustMode;
	}

	/**
	 * 旧テーブル高さ自動調節モードを設定します。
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
	public ExclusiveControlPoint getExclusiveControlPoint() {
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
	 * @return 一括更新ボタンボタン表示ラベル
	 */
	public String getBulkUpdateDisplayLabel() {
		return bulkUpdateDisplayLabel;
	}

	/**
	 * 一括更新ボタンボタン表示ラベルを設定します。
	 * @param bulkUpdateDisplayLabel 一括更新ボタンボタン表示ラベル
	 */
	public void setBulkUpdateDisplayLabel(String bulkUpdateDisplayLabel) {
		this.bulkUpdateDisplayLabel = bulkUpdateDisplayLabel;
	}

	/**
	 * 多言語設定情報を取得します。
	 * @return 多言語設定情報
	 */
	public List<LocalizedStringDefinition> getLocalizedBulkUpdateDisplayLabel() {
		return localizedBulkUpdateDisplayLabel;
	}

	/**
	 * 多言語設定情報を設定します。
	 * @param localizedBulkUpdateDisplayLabel 多言語設定情報
	 */
	public void setLocalizedBulkUpdateDisplayLabel(List<LocalizedStringDefinition> localizedBulkUpdateDisplayLabel) {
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
	 * 親子関係の参照を物理削除するかを取得します。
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
	 * 更新時に強制的に更新処理を行うかを取得します。
	 * @return forceUpdate 更新時に強制的に更新処理を行うか
	 */
	public boolean isForceUpadte() {
		return forceUpadte;
	}

	/**
	 * 更新時に強制的に更新処理を行うかを設定します。
	 * @param forceUpadte 更新時に強制的に更新処理を行うか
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

	public DeleteAllCommandTransactionType getDeleteAllCommandTransactionType() {
		return deleteAllCommandTransactionType;
	}

	public void setDeleteAllCommandTransactionType(DeleteAllCommandTransactionType deleteAllCommandTransactionType) {
		this.deleteAllCommandTransactionType = deleteAllCommandTransactionType;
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

	public BulkUpdateAllCommandTransactionType getBulkUpdateAllCommandTransactionType() {
		return bulkUpdateAllCommandTransactionType;
	}

	public void setBulkUpdateAllCommandTransactionType(
			BulkUpdateAllCommandTransactionType bulkUpdateAllCommandTransactionType) {
		this.bulkUpdateAllCommandTransactionType = bulkUpdateAllCommandTransactionType;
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
	 * カスタムスタイルのキーを取得します。
	 * @return カスタムスタイルのキー
	 */
	public String getScriptKey() {
		return scriptKey;
	}

	/**
	 * カスタムスタイルのキーを設定します。
	 * @param scriptKey カスタムスタイルのキー
	 */
	public void setScriptKey(String scriptKey) {
		this.scriptKey = scriptKey;
	}

}
