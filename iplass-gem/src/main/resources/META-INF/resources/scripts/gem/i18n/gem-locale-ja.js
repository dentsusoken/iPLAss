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

scriptContext.gem.locale.apendCategory("common");
scriptContext.gem.locale.common.cancel = "キャンセル";
scriptContext.gem.locale.common.name = "名前";
scriptContext.gem.locale.common.numcheckMsg = "数値を入力してください。";
scriptContext.gem.locale.common.pleaseSelect = "選択してください";
scriptContext.gem.locale.common.requiredMsg = "{0}を入力してください。";
scriptContext.gem.locale.common.numFormatErrorMsg = "{0}は数値を入力してください。";
scriptContext.gem.locale.common.stringFormatErrorMsg = "{0}は条件に合う文字列を入力してください。 "
scriptContext.gem.locale.common.dateFormatErrorMsg = "{0}は日付を正しく入力してください。({1})";
scriptContext.gem.locale.common.timeFormatErrorMsg = "{0}は時間を正しく入力してください。({1})";
scriptContext.gem.locale.common.timestampFormatErrorMsg = "{0}は日付もしくは時間を正しく入力してください。({1})";
scriptContext.gem.locale.common.maxOfDetailSearchItemsWarningMsg = "検索条件の上限数に達したので、これ以上は追加できません。";
scriptContext.gem.locale.common.fixedSearchFilterRequiredMsg = "定型検索の条件を選択してください。";

scriptContext.gem.locale.apendCategory("binary");
scriptContext.gem.locale.binary.deleteLink = "削除";
scriptContext.gem.locale.binary.failedToFileUpload = "ファイルのアップロードに失敗しました。";
scriptContext.gem.locale.binary.filesLimitOver = "アップロード可能なファイル数は{0}ファイルまでです。";
scriptContext.gem.locale.binary.notVewFlash = "Flashを表示できません。";

scriptContext.gem.locale.apendCategory("date");
scriptContext.gem.locale.date.datepickerBtn = "カレンダーから入力";
scriptContext.gem.locale.date.timepickerBtn = "スライダーから入力";
scriptContext.gem.locale.date.pickerClearBtn = "クリア";
scriptContext.gem.locale.date.validateDateErrMsg = "日付を正しく入力してください。({0})";
scriptContext.gem.locale.date.validateTimeErrMsg = "時間を正しく入力してください。({0})";
scriptContext.gem.locale.date.validateTimestampErrMsg = "日付もしくは時間を正しく入力してください。({0})";

scriptContext.gem.locale.apendCategory("reference");
scriptContext.gem.locale.reference.deleteBtn = "削除";
scriptContext.gem.locale.reference.deleteLabel = "削除";
scriptContext.gem.locale.reference.detail = "詳細";
scriptContext.gem.locale.reference.duplicateData = "重複のデータ。";
scriptContext.gem.locale.reference.notSelectedData = "対象データが未選択です。";
scriptContext.gem.locale.reference.edit = "編集";
scriptContext.gem.locale.reference.noResult = "データが見つかりません。";
scriptContext.gem.locale.reference.pleaseSelectAny = "{0} を選択してください";
scriptContext.gem.locale.reference.specifyCondition = "検索条件を指定してください。";

scriptContext.gem.locale.apendCategory("modal");
scriptContext.gem.locale.modal.closeLink = "閉じる";
scriptContext.gem.locale.modal.maximizeLink = "最大化";
scriptContext.gem.locale.modal.restoreLink = "元に戻す";

scriptContext.gem.locale.apendCategory("error");
scriptContext.gem.locale.error.errOccurred = "エラーが発生しました";
scriptContext.gem.locale.error.permissionErrOccurred = "未ログイン（セッションのタイムアウト）、もしくは権限がありません";
scriptContext.gem.locale.error.maintenanceErrOccurred = "当サイトはシステムメンテナンスのため、一時的にサービスを提供することができません。\nしばらく時間をおいてから再度アクセスして下さい。 ";

scriptContext.gem.locale.apendCategory("pager");
scriptContext.gem.locale.pager.count = "件";
scriptContext.gem.locale.pager.next = "次を表示";
scriptContext.gem.locale.pager.page = "ページ";
scriptContext.gem.locale.pager.previous = "前を表示";

scriptContext.gem.locale.apendCategory("purge");
scriptContext.gem.locale.purge.line = "{0}行目：{1}";
scriptContext.gem.locale.purge.notSelected = "「元に戻す」、もしくは「ゴミ箱から削除」対象のデータが未選択です。";

scriptContext.gem.locale.apendCategory("filter");
scriptContext.gem.locale.filter.fromTo = "～";
scriptContext.gem.locale.filter.EQ = "等しい";
scriptContext.gem.locale.filter.GE = "以上";
scriptContext.gem.locale.filter.GT = "より大きい";
scriptContext.gem.locale.filter.IC = "含む";
scriptContext.gem.locale.filter.IN = "いずれかと等しい";
scriptContext.gem.locale.filter.LE = "以下";
scriptContext.gem.locale.filter.LT = "より小さい";
scriptContext.gem.locale.filter.LW = "後方一致";
scriptContext.gem.locale.filter.NE = "等しくない";
scriptContext.gem.locale.filter.NIC = "含まない";
scriptContext.gem.locale.filter.NL = "値が設定されていない";
scriptContext.gem.locale.filter.NNL = "値が設定されている";
scriptContext.gem.locale.filter.RG = "範囲";
scriptContext.gem.locale.filter.SW = "前方一致";

scriptContext.gem.locale.apendCategory("calendar");
scriptContext.gem.locale.calendar.addItemBottom = "下部に項目を追加";
scriptContext.gem.locale.calendar.cond = "条件";
scriptContext.gem.locale.calendar.filter = "フィルター";
scriptContext.gem.locale.calendar.filterAppointButton = "条件指定";
scriptContext.gem.locale.calendar.filterCondExist = "フィルター条件有";
scriptContext.gem.locale.calendar.filterReleaseButton = "条件解除";
scriptContext.gem.locale.calendar.fixedFilter = "定型フィルター";
scriptContext.gem.locale.calendar.keyword = "キーワード";
scriptContext.gem.locale.calendar.search = "検索";
scriptContext.gem.locale.calendar.searchItem = "検索項目";
scriptContext.gem.locale.calendar.withoutEntity = "{0}を検索対象から外す";

scriptContext.gem.locale.apendCategory("application");
scriptContext.gem.locale.application.specifyDescription = "生成するトークンの説明を入力してください。";

scriptContext.gem.locale.apendCategory("quill");
scriptContext.gem.locale.quill.imageUrlPrompt = "画像のURLを入力してください";
scriptContext.gem.locale.quill.imageUrlInvalid = "有効な画像URLを指定してください。";
scriptContext.gem.locale.quill.tableUp = {
	fullCheckboxText: "全幅の表を挿入",
	customBtnText: "カスタム",
	confirmText: "確定",
	cancelText: "キャンセル",
	rowText: "行",
	colText: "列",
	notPositiveNumberError: "正の整数を入力してください",
	custom: "カスタム",
	clear: "クリア",
	transparent: "透明",
	perWidthInsufficient: "パーセント幅が不足しています。操作を完了するには表を固定幅に変換する必要があります。続行しますか？",
	CopyCell: "セルをコピー",
	CutCell: "セルを切り取り",
	InsertTop: "上に行を挿入",
	InsertRight: "右に列を挿入",
	InsertBottom: "下に行を挿入",
	InsertLeft: "左に列を挿入",
	MergeCell: "セルを結合",
	SplitCell: "セルを分割",
	DeleteRow: "行を削除",
	DeleteColumn: "列を削除",
	DeleteTable: "表を削除",
	BackgroundColor: "背景色を設定",
	BorderColor: "罫線の色を設定",
	FreezeRow: "この行まで固定",
	UnfreezeRow: "行の固定を解除",
	FreezeCol: "この列まで固定",
	UnfreezeCol: "列の固定を解除",
	SwitchWidth: "表の幅を切り替え",
	InsertCaption: "表題を挿入",
	ToggleTdBetweenTh: "セルを見出しセルと切り替え",
	ConvertTothead: "ヘッダー行に変換",
	ConvertTotfoot: "フッター行に変換"
};
