<%--
 Copyright (C) 2018 DENTSU SOKEN INC. All Rights Reserved.

 Unless you have purchased a commercial license,
 the following license terms apply:

 This program is free software: you can redistribute it and/or modify
 it under the terms of the GNU Affero General Public License as
 published by the Free Software Foundation, either version 3 of the
 License, or (at your option) any later version.

 This program is distributed in the hope that it will be useful,
 but WITHOUT ANY WARRANTY; without even the implied warranty of
 MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 GNU Affero General Public License for more details.

 You should have received a copy of the GNU Affero General Public License
 along with this program. If not, see <https://www.gnu.org/licenses/>.
 --%>

<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="m" uri="http://iplass.org/tags/mtp"%>
<%@ page language="java" contentType="text/html; charset=utf-8" pageEncoding="utf-8" trimDirectiveWhitespaces="true"%>

<%@ page import="java.util.*" %>
<%@ page import="org.iplass.mtp.auth.AuthContext" %>
<%@ page import="org.iplass.mtp.entity.definition.*" %>
<%@ page import="org.iplass.mtp.entity.definition.properties.*"%>
<%@ page import="org.iplass.mtp.entity.Entity" %>
<%@ page import="org.iplass.mtp.entity.permission.EntityPermission" %>
<%@ page import="org.iplass.mtp.util.StringUtil" %>
<%@ page import="org.iplass.mtp.view.generic.*" %>
<%@ page import="org.iplass.mtp.view.generic.editor.*" %>
<%@ page import="org.iplass.mtp.view.generic.element.Button" %>
<%@ page import="org.iplass.mtp.view.generic.element.Element" %>
<%@ page import="org.iplass.mtp.view.generic.element.section.*" %>
<%@ page import="org.iplass.mtp.view.generic.element.property.*" %>
<%@ page import="org.iplass.mtp.web.template.TemplateUtil" %>
<%@ page import="org.iplass.mtp.web.WebRequestConstants" %>
<%@ page import="org.iplass.gem.command.generic.bulk.MultiBulkUpdateFormViewData" %>
<%@ page import="org.iplass.gem.command.generic.bulk.MultiBulkUpdateListCommand" %>
<%@ page import="org.iplass.gem.command.generic.bulk.MultiBulkUpdateAllCommand" %>
<%@ page import="org.iplass.gem.command.Constants" %>
<%@ page import="org.iplass.gem.command.GemResourceBundleUtil" %>
<%@ page import="org.iplass.gem.command.ViewUtil" %>

<%!
	boolean isSelectAllPage(Boolean selectAllPage) {
		return selectAllPage != null && selectAllPage;
	}

	boolean isSelectAll(String selectAllType) {
		return "all".equals(selectAllType);
	}

	boolean isFirstSelect(String selectAllType) {
		return StringUtil.isEmpty(selectAllType);
	}

	boolean canBulkUpdate(String defName, PropertyItem pi) {
		if (!EntityViewUtil.isDisplayElement(defName, pi.getElementRuntimeId(), OutputType.BULK, null)
				|| pi.getEditor() instanceof UserPropertyEditor
				|| pi.getEditor() instanceof ExpressionPropertyEditor
				|| pi.getEditor() instanceof AutoNumberPropertyEditor) {
			return false;
		}
		return true;
	}
%>
<%
	//権限確認用
	AuthContext auth = AuthContext.getCurrentContext();

	//コマンドから
	MultiBulkUpdateFormViewData data = (MultiBulkUpdateFormViewData) request.getAttribute(Constants.DATA);
	Boolean selectAllPage = (Boolean) request.getAttribute(Constants.BULK_UPDATE_SELECT_ALL_PAGE);
	String selectAllType = (String) request.getAttribute(Constants.BULK_UPDATE_SELECT_TYPE);
	String searchCond = (String) request.getAttribute(Constants.SEARCH_COND);
	String message = (String) request.getAttribute(Constants.MESSAGE);
	Integer count = (Integer) request.getAttribute(Constants.BULK_UPDATE_COUNT);
	Integer updated = (Integer) request.getAttribute(Constants.BULK_UPDATED_COUNT);

	//排他制御チェックエラー（更新ダイアログが開く時）
	Boolean isExCheckErr = (Boolean) request.getAttribute(Constants.BULK_UPDATE_EXCHECK_ERR);
	if (isExCheckErr == null) isExCheckErr = false;

	boolean isSuccess = Constants.CMD_EXEC_SUCCESS.equals(request.getAttribute(WebRequestConstants.COMMAND_RESULT));
	boolean isSelectAllPage = isSelectAllPage(selectAllPage);
	//全選択フラグ
	boolean isSelectAll = isSelectAll(selectAllType);

	OutputType type = OutputType.BULK;
	EntityDefinition ed = data.getEntityDefinition();
	BulkFormView form = data.getView();

	String defName = data.getEntityDefinition().getName();
	String viewName = form.getName();
	//表示名
	String displayName = TemplateUtil.getMultilingualString(form.getTitle(), form.getLocalizedTitleList(),
	data.getEntityDefinition().getDisplayName(), data.getEntityDefinition().getLocalizedDisplayNameList());

	String contextPath = TemplateUtil.getTenantContextPath();

	String updateAction = "";
	if (StringUtil.isNotBlank(form.getUpdateActionName())) {
		updateAction = contextPath + "/" + form.getUpdateActionName();
	} else {
		updateAction = contextPath + "/" + MultiBulkUpdateListCommand.BULK_UPDATE_ACTION_NAME;
	}

	String updateAllAction = "";
	if (StringUtil.isNotBlank(form.getUpdateAllActionName())) {
		updateAllAction = contextPath + "/" + form.getUpdateAllActionName();
	} else {
		updateAllAction = contextPath + "/" + MultiBulkUpdateAllCommand.BULK_UPDATE_ALL_ACTION_NAME;
	}

	String action = isSelectAll ? updateAllAction : updateAction;

	//編集対象情報
	List<String> oids = new ArrayList<String>();
	List<String> versions = new ArrayList<String>();
	List<String> updateDates = new ArrayList<String>();
	// 検索結果一覧チェックを付け直すため
	List<String> id = new ArrayList<String>();
	if (data.getSelected() != null) {
		for (Map.Entry<Integer, Entity> entry : data.getSelected().entrySet()) {
			oids.add(entry.getKey() + "_" + entry.getValue().getOid());
			versions.add(entry.getKey() + "_" + entry.getValue().getVersion());
			updateDates.add(entry.getKey() + "_" + entry.getValue().getUpdateDate().getTime());
			id.add("\"" + entry.getValue().getOid() + "_" + entry.getValue().getVersion() + "\"");
		}
	}

	//各プロパティでの権限チェック用に定義名をリクエストに保存
	request.setAttribute(Constants.DEF_NAME, defName);
	request.setAttribute(Constants.ROOT_DEF_NAME, defName); //NestTableの場合にDEF_NAMEが置き換わるので別名でRootのDefNameをセット

	//editor以下で参照するパラメータ
	request.setAttribute(Constants.VIEW_NAME, viewName);

	//section以下で参照するパラメータ
	request.setAttribute(Constants.OUTPUT_TYPE, type);
	request.setAttribute(Constants.BULK_UPDATE_USE_BULK_VIEW, true); //BulkView利用フラグ
	request.setAttribute(Constants.ENTITY_DEFINITION, data.getEntityDefinition());
%>
<div class="bulk-edit">
<h3 class="hgroup-02 hgroup-02-01"><%=GemResourceBundleUtil.resourceString("generic.bulk.title", displayName)%></h3>
<span class="error page-error"></span>
<%
	if (isSuccess) {
		//更新に成功した場合
		if (count != null) {
%>
<span class="success"><%=GemResourceBundleUtil.resourceString("command.generic.bulk.BulkUpdateListCommand.successMsg", updated)%></span>
<%
		}
	} else {
%>
<span class="error"><c:out value="<%=message%>"/></span>
<%
		//分割トランザクションの場合、一部データの更新に成功した可能性があります。
		if (count != null && updated > 0) {
%>
<span class="error"><%=GemResourceBundleUtil.resourceString("command.generic.bulk.BulkUpdateListCommand.failedMsg", count, count - updated)%></span>
<%
		}
	}

	if (form.isValidJavascriptBulkPage() && StringUtil.isNotBlank(form.getJavaScript())) {
		//View定義で設定されたJavaScript
%>
<script type="text/javascript">
<%=form.getJavaScript()%><%-- XSS対応-メタの設定のため対応なし(form.getJavaScript) --%>
</script>
<%
	}
%>
<form id="detailForm" method="post" action="<%=action%>">
<%
	if (!isSelectAll) {
%>
<input type="hidden" name="defName" value="<c:out value="<%=defName%>"/>" />
<input type="hidden" name="viewName" value="<c:out value="<%=viewName%>"/>" />
<%
	}
	if(selectAllPage != null) {
%>
<input type="hidden" name="selectAllPage" value="<c:out value="<%=selectAllPage%>"/>" />
<%
	}
	if(selectAllType != null) {
%>
<input type="hidden" name="selectAllType" value="<c:out value="<%=selectAllType%>"/>" />
<%
	}
	if(searchCond != null) {
%>
<input type="hidden" name="searchCond" value="<c:out value="<%=searchCond%>"/>" />
<%
	}
	if (!isSelectAll && oids != null && oids.size() > 0) {
		for (String  oid : oids) {
%>
<input type="hidden" name="oid" value="<c:out value="<%=oid%>"/>" />
<%
		}
	}
	if (!isSelectAll && updateDates != null && updateDates.size() > 0) {
		for (String updateDate : updateDates) {
%>
<input type="hidden" name="timestamp" value="<c:out value="<%=updateDate%>"/>" />
<%
		}
	}
	if (!isSelectAll && versions != null && versions.size() > 0) {
		for (String version : versions) {
%>
<input type="hidden" name="version" value="<c:out value="<%=version%>"/>" />
<%
		}
	}
%>
<div class="formArchive">
<div>
<table class="tbl-section mb10">
<tbody>
<%
	if (isSelectAllPage) {
%>
<tr>
<th class="section-data col1" rowspan="2">${m:rs("mtp-gem-messages", "generic.bulk.selectBulkUpdateType")}</th>
<td class="section-data col1"><label><input type="radio" name="selectAllType" value="select" <%=!isSelectAll ? "checked" : ""%>>${m:rs("mtp-gem-messages", "generic.bulk.updateRow")}</label></td>
</tr>
<tr>
<td class="section-data col1"><label><input type="radio" name="selectAllType" value="all" <%=isSelectAll ? "checked" : ""%>>${m:rs("mtp-gem-messages", "generic.bulk.updateAll")}<span id="bulkUpdateCount"></span></label></td>
</tr>
<script>
$(function() {
	var $radio = $(":radio[name='selectAllType']");
	var createSearchCondParams = function() {
		var searchCond = $(":hidden[name='searchCond']").val();
		// 検索条件を元に一括更新
		if (searchCond && searchCond.length > 0) {
			var $form = $(this);
			var params = parseSearchCond(searchCond);
			if (params.length > 0) {
				for (var i = 0; i < params.length; i++) {
					var param = params[i];
					if ($(":hidden[name='" + param.key + "']").length > 0) {
						$(":hidden[name='" + param.key + "']").val(param.val);
					} else {
						$("<input />").attr({type:"hidden", name:param.key, value:param.val}).appendTo($form);
					}
				}
			}
		}
	};

	$("#detailForm").on("submit", createSearchCondParams);

	$radio.on("change", function(){
		if ($(this).val() == "all") {
			$("#detailForm").attr("action", "<%=StringUtil.escapeJavaScript(updateAllAction) %>").on("submit", createSearchCondParams);
		} else {
			$("#detailForm").attr("action", "<%=StringUtil.escapeJavaScript(updateAction) %>").off("submit", createSearchCondParams);
		}
	});
	//二回目以降は選択不可にする
	if ("<%=isFirstSelect(selectAllType)%>" == "false") {
		$radio.prop("disabled", true);
	}
})
</script>
<%
	}
%>
</tbody>
</table>
</div>
<%
	for (Section section : form.getSections()) {
		if (!EntityViewUtil.isDisplayElement(defName, section.getElementRuntimeId(), OutputType.BULK, null)) continue;
		request.setAttribute(Constants.ELEMENT, section);

		String path = EntityViewUtil.getJspPath(section, ViewConst.DESIGN_TYPE_GEM);
		if (path != null) {
%>
<jsp:include page="<%=path %>" />
<%
		}
	}
%>
<div class="operation-bar operation-bar_bottom">
<ul class="list_operation edit-bar">
<%
	if (form.getButtons().size() > 0) {
		for (Button button : form.getButtons()) {
			if (EntityViewUtil.isDisplayElement(defName, button.getElementRuntimeId(), OutputType.BULK, null)) {
				String cssClass = button.isPrimary() ? "gr-btn" : "gr-btn-02";
				if (StringUtil.isNotBlank(button.getStyle())) {
					cssClass = button.getStyle();
				}
				String customStyle = "";
				if (StringUtil.isNotBlank(button.getInputCustomStyle())) {
					customStyle = EntityViewUtil.getCustomStyle(defName, form.getScriptKey(), button.getInputCustomStyleScriptKey(), null, null);
				}
				String displayLabel = TemplateUtil.getMultilingualString(button.getDisplayLabel(), button.getLocalizedDisplayLabelList());
%>
<%-- XSS対応-メタの設定のため対応なし(button.getOnclickEvent()) --%>
<li class="btn"><input class="<c:out value="<%=cssClass %>"/>" style="<c:out value="<%=customStyle %>"/>" type="button" value="<c:out value="<%=displayLabel %>"/>" onclick="<%=button.getOnclickEvent() %>" /></li>
<%
			}
		}
	}

	if (auth.checkPermission(new EntityPermission(defName, EntityPermission.Action.UPDATE))) {
		//ボタンの表示ラベル
		String bulkUpdateDisplayLabel = GemResourceBundleUtil.resourceString("generic.bulk.update");
		String localizedUpdateDisplayLabel = TemplateUtil.getMultilingualString(form.getUpdateDisplayLabel(), form.getLocalizedUpdateDisplayLabelList());
		if (StringUtil.isNotBlank(localizedUpdateDisplayLabel)) {
			bulkUpdateDisplayLabel = localizedUpdateDisplayLabel;
		}
		if (isExCheckErr) {
%>
<li class="btn save-btn"><input id="bulkUpdateBtn" type="button" class="gr-btn-02" value="<c:out value="<%=bulkUpdateDisplayLabel %>" />" disabled="disabled" /></li>
<%
		} else {
%>
<li class="btn save-btn"><input id="bulkUpdateBtn" type="button" class="gr-btn" value="<c:out value="<%=bulkUpdateDisplayLabel %>" />" onclick="onclick_bulkupdate(this)" /></li>
<%
		}
	}
%>
<li class="mt05 cancel-link"><a href="javascript:void(0)" onclick="onclick_cancel()">${m:rs("mtp-gem-messages", "generic.bulk.cancel")}</a></li>
</ul>
</div>
</div>
${m:outputToken('FORM_XHTML', true)}
</form>
<input type="hidden" id="confirmEditSave" value="<%=ViewUtil.isConfirmEditSave()%>" />
<script type="text/javascript">
function onclick_cancel() {
	$("#modal-dialog-root .modal-close", parent.document).trigger("click");
}
function appendSearchCondParamsForSelectedBulkUpdate() {
	const form = document.getElementById("detailForm");
	if (!form) return;

	const $form = $(form);
	$form.find("input[data-search-cond-param='true']").remove();
	const $selectedType = $form.find(":radio[name='selectAllType']:checked");
	const isUpdateAll = $selectedType.length > 0
			? $selectedType.val() === "all"
			: $form.find(":hidden[name='selectAllType']").val() === "all";
	const searchCond = $form.find(":hidden[name='searchCond']").val();
	if (isUpdateAll || !searchCond) return;

	const params = parseSearchCond(searchCond);
	$('<input />').attr({type:"hidden", name:"__searchCondParamsPresent", value:"true", "data-search-cond-param":"true"}).appendTo($form);

	for (let i = 0; i < params.length; i++) {
		const param = params[i];
		if (!param.key) continue;
		const name = "__searchCondParam_" + encodeURIComponent(param.key);
		$('<input />').attr({type:"hidden", name:name, value:param.val, "data-search-cond-param":"true"}).appendTo($form);
	}
}
function onclick_bulkupdate(target){
	if (!validation()) return;
	if ($("#confirmEditSave").val() == "true" && !confirm("${m:rs('mtp-gem-messages', 'generic.bulk.updateMsg')}")) {
		return;
	}
	$(target).prop("disabled", true);
	$("#detailForm").submit();
}
function onDialogClose() {
	var edited = <%=count != null && updated > 0 %>;
	if (!edited) return true;
	var func = parent.document.scriptContext["bulkUpdateModalWindowCallback"];
	if (func && $.isFunction(func)) {
		var id = "<%=isSelectAll%>" == "true" ? "all" : <%=Arrays.toString(id.toArray())%>;
		func.call(parent.window, id);
	}
	return true;
}
function validation() {
	<%-- common.js --%>
	var ret = editValidate();
	var message = !ret ? "${m:rs('mtp-gem-messages', 'command.generic.detail.DetailCommandBase.inputErr')}" : "";
	$(".bulk-edit > .page-error").text(message);
	return ret;
}
$(function() {
	const $form = $("#detailForm");
	$form.on("submit", appendSearchCondParamsForSelectedBulkUpdate);
	$form.find(":radio[name='selectAllType']").on("change", appendSearchCondParamsForSelectedBulkUpdate);
	// ネイティブの form.submit() は submit イベントを発火しないため、送信前からパラメータを保持する。
	appendSearchCondParamsForSelectedBulkUpdate();

	// タイトルの設定
	$("#modal-title", parent.document).text("<%=displayName%>");<%-- XSS対応-メタの設定のため対応なし(displayName) --%>
<%
	if (form.isDialogMaximize()) {
%>
	$("#modal-dialog-root .modal-maximize", parent.document).click();
<%
	}
%>
	// 一括更新件数
	var func = parent.document.scriptContext["countBulkUpdate"];
	if(func && $.isFunction(func)) {
		func(this, function(count){
			var bulkUpdateItem = "${m:rs('mtp-gem-messages', 'generic.bulk.updateItem')}";
			bulkUpdateItem = bulkUpdateItem.replace("{0}", count);
			$("#bulkUpdateCount").text(bulkUpdateItem);
			// 検索条件で一括更新した後、該当するデータの件数が0件になった場合、一括更新ボタンを無効化にします。
			if ("" + count === "0") {
				$("#bulkUpdateBtn").prop("disabled", true);
			}
		});
	}
})
</script>
</div>
