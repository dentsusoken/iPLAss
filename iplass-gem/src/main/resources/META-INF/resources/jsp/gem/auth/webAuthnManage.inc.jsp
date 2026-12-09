<%--
 Copyright (C) 2025 DENTSU SOKEN INC. All Rights Reserved.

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
<%@page import="java.util.List"%>
<%@page import="org.iplass.mtp.util.StringUtil" %>
<%@page import="org.iplass.mtp.impl.auth.AuthContextHolder"%>
<%@page import="org.iplass.mtp.impl.core.ExecuteContext"%>
<%@page import="org.iplass.mtp.impl.auth.authenticate.webauthn.command.RegistrationOptionsCommand"%>
<%@page import="org.iplass.mtp.impl.auth.authenticate.webauthn.command.RegistrationCommand"%>
<%@page import="org.iplass.mtp.impl.auth.authenticate.webauthn.command.DeregistrationCommand"%>
<%@page import="org.iplass.mtp.impl.auth.authenticate.webauthn.command.KeyNameUpdateCommand"%>
<%@page import="org.iplass.mtp.impl.auth.authenticate.webauthn.command.KeyListCommand"%>
<%@page import="org.iplass.gem.command.auth.GenerateAuthTokenCommand"%>
<%@page import="org.iplass.gem.command.auth.RevokeApplicationCommand"%>
<%@page import="org.iplass.mtp.tenant.TenantAuthInfo"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<%@taglib prefix="m" uri="http://iplass.org/tags/mtp"%>
<%@page language="java" contentType="text/html; charset=utf-8" pageEncoding="utf-8" trimDirectiveWhitespaces="true" %>

<%
TenantAuthInfo tenantAuthInfo = ExecuteContext.getCurrentContext().getCurrentTenant().getTenantConfig(TenantAuthInfo.class);
List<String> waList = AuthContextHolder.getAuthContext().getPolicy().getMetaData().getWebAuthnDefinition();
boolean isWebAuthnEnabled = tenantAuthInfo.isUseWebAuthn() && waList != null && waList.size() > 0;

if (isWebAuthnEnabled) {
	String webapiDefinitionName = StringUtil.isEmpty(tenantAuthInfo.getWebAuthnDefinitionName()) ? "" : "/" + tenantAuthInfo.getWebAuthnDefinitionName();
	String regOptionsWebApi = RegistrationOptionsCommand.WEBAPI_NAME + webapiDefinitionName;
	String regWebApi        = RegistrationCommand.WEBAPI_NAME + webapiDefinitionName;
%>


<h3 class="hgroup-02 hgroup-02-01">${m:rs("mtp-gem-messages", "auth.webAuthnManage.passkeyManage")}</h3>
<p id="noWebAuthnRegister" class="mb30"><span class="success">${m:rs("mtp-gem-messages", "auth.webAuthnManage.noPasskeySupport")}</span></p>

<div id="webAuthnRegister" style="display:none;">
<div id="noWebAuthnList" class="mb20"><span class="success">${m:rs("mtp-gem-messages", "auth.webAuthnManage.passkeySupport")}</span></div>
<div id="webAuthnListSection" class="formArchive" style="display:none;">
<table class="tbl-section">
<tbody>
</tbody>
</table>
</div>
<p id="webAuthnRegisterSection" class="mb30"><input type="button" value="${m:rs('mtp-gem-messages', 'auth.webAuthnManage.register')}" class="gr-btn register-wa" name="register"/></p>
</div>
<div id="webAuthnKeyNameDialog" class="mtp-jq-dialog" title="<c:out value="${m:rs('mtp-gem-messages', 'auth.webAuthnManage.keyNameDialogTitleRename')}" />" style="display:none;">
<fieldset>
<div>
<label for="webAuthnKeyName">
	<c:out value="${m:rs('mtp-gem-messages', 'auth.webAuthnManage.keyName')}" />
</label>
<input type="text" id="webAuthnKeyName" class="form-size-01 inpbr" style="width:220px;" maxlength="<%= KeyNameUpdateCommand.MAX_KEY_NAME_LENGTH %>" />
</div>
</fieldset>
</div>
<script>
$(function() {

	let keyNameTargetKey = null;
	let keyNameSubmitting = false;
	const $keyNameInput = $('#webAuthnKeyName');
	const $keyNameDialog = $('#webAuthnKeyNameDialog').dialog({
		autoOpen: false,
		modal: true,
		resizable: false,
		height: 'auto',
		width: 360,
		buttons: [{
			text: "${m:escJs(m:rs('mtp-gem-messages', 'auth.webAuthnManage.keyNameOk'))}",
			class: "dialog-csvdl-btn",
			click: submitKeyName
		}, {
			text: "${m:escJs(m:rs('mtp-gem-messages', 'auth.webAuthnManage.keyNameCancel'))}",
			click: () => $keyNameDialog.dialog('close')
		}],
		close: () => {
			keyNameTargetKey = null;
		}
	}).on('dialogopen', () => {
		adjustDialogLayer($('.ui-widget-overlay'));
		$keyNameInput.trigger('focus');
	});
	const $dialogButtons = $keyNameDialog.dialog('widget').find('.ui-dialog-buttonset button');

	$keyNameInput.on('keydown', e => {
		// IME 変換確定の Enter では送信しない。jQuery のイベントは isComposing を持たないため originalEvent を参照する。
		// Safari は確定の Enter で isComposing が false になるため keyCode も判定する。
		if (e.key !== 'Enter' || e.originalEvent.isComposing || e.keyCode === 229) {
			return;
		}
		e.preventDefault();
		submitKeyName();
	});

	function openKeyNameDialog(key, currentName) {
		keyNameTargetKey = key;
		$keyNameInput.val(currentName);
		$keyNameDialog.dialog('open');
	}

	function submitKeyName() {
		// Enter キーはボタンの disabled を経由しないため、リクエスト中の再送はここで止める
		if (keyNameSubmitting) {
			return;
		}
		keyNameSubmitting = true;
		// 二重送信を防ぐため、リクエスト中はダイアログのボタンを無効化する
		$dialogButtons.prop('disabled', true);
		webapiJson("<%=KeyNameUpdateCommand.WEBAPI_NAME%>", {
			type: "POST",
			cache: false,
			data: JSON.stringify({
				<%=KeyNameUpdateCommand.PARAM_KEY_ID%>: keyNameTargetKey,
				<%=KeyNameUpdateCommand.PARAM_KEY_NAME%>: $keyNameInput.val()
			}),
			success: () => {
				$keyNameDialog.dialog('close');
				keyList();
			},
			// サーバ側の英語メッセージを表示せず、GEM のローカライズ済みエラー通知を利用する。
			error: alertErrMessage,
			complete: () => {
				keyNameSubmitting = false;
				$dialogButtons.prop('disabled', false);
			}
		});
	}

	function register() {
		webapiJson("<%= regOptionsWebApi %>" ,{
			type: "POST",
			cache: false,
			data: '{}',
			success: function(optionsJson) {
				let options;
				if (typeof PublicKeyCredential.parseCreationOptionsFromJSON === 'function') {
					options = PublicKeyCredential.parseCreationOptionsFromJSON(optionsJson);
				} else {
					//for Safari 
					options = optionsJson;
					options.challenge = base64UrlDecode(options.challenge);
					options.user.id = base64UrlDecode(options.user.id);
				}

				navigator.credentials.create({ publicKey: options })
					.then(function(credential) {
						let credentialData;
						if (typeof credential.toJSON === 'function') {
							credentialData = credential.toJSON();
						} else {
							//for Safari 
							credentialData = {
								id: credential.id,
								type: credential.type,
								rawId: base64UrlEncode(credential.rawId),
								clientExtensionResults: credential.getClientExtensionResults(),
								response: {
									clientDataJSON: base64UrlEncode(credential.response.clientDataJSON),
									attestationObject: base64UrlEncode(credential.response.attestationObject),
									transports: credential.response.getTransports(),
									authenticatorData: base64UrlEncode(credential.response.getAuthenticatorData()),
									publicKey: base64UrlEncode(credential.response.getPublicKey()),
									publicKeyAlgorithm: credential.response.getPublicKeyAlgorithm()
								}
							};
							if (credential.authenticatorAttachment) {
								credentialData.authenticatorAttachment = credential.authenticatorAttachment;
							}
						}
						
						webapiJson("<%= regWebApi %>" ,{
							type: "POST",
							cache: false,
							data: JSON.stringify(credentialData),
							success: function(response) {
								keyList();
							}
						});
					});
			}
		});
	}
	
	function deregister(params) {
		if (confirm("${m:rs('mtp-gem-messages', 'auth.webAuthnManage.deleteMsg')}")) {
			webapiJson("<%=DeregistrationCommand.WEBAPI_NAME%>" ,{
				type: "POST",
				cache: false,
				data: JSON.stringify(params),
				success: function(response) {
					keyList();
				}
			});
		}
	}
	
	function keyList() {
		webapi("<%=KeyListCommand.WEBAPI_NAME%>" ,{
			type: "GET",
			cache: false,
			success: function(response) {
				if (response.list.length > 0) {
					const datetimeFormat = dateUtil.getOutputDatetimeFormat();
					const rows = response.list.map(item => {
						let passkeyRow = `<tr><td class="section-data col1"><span class="wa-key-name"></span><br>
							${m:rs('mtp-gem-messages', 'auth.webAuthnManage.registrationDate')}&nbsp;\${dateUtil.format(item.startDate, datetimeFormat)}`;
						if (item.lastLoginDate) {
							passkeyRow += `<br>${m:rs('mtp-gem-messages', 'auth.webAuthnManage.lastLoginDate')}&nbsp;\${dateUtil.format(item.lastLoginDate, datetimeFormat)}`;
						}
						passkeyRow += `</td><td class="section-data col1"><input type="button" value="${m:rs('mtp-gem-messages', 'auth.webAuthnManage.keyNameEdit')}" class="gr-btn rename-wa" name="rename"/>&nbsp;<input type="button" value="${m:rs('mtp-gem-messages', 'auth.webAuthnManage.delete')}" class="gr-btn deregister-wa" name="deregister"></td></tr>`;
						const passkeyRowEl = $(passkeyRow);
						// キー名はユーザー入力のため、HTML 文字列連結ではなく text() で挿入する
						passkeyRowEl.find('.wa-key-name').text(item.keyName);
						passkeyRowEl.find('.deregister-wa').attr('data-token-key', item.key);
						passkeyRowEl.find('.rename-wa')
								.attr('data-token-key', item.key)
								.attr('data-current-key-name', item.keyName);
						return passkeyRowEl;
					});
					$('#webAuthnListSection table tbody')
							.empty()
							.append(`<tr><th class="section-data col1" rowspan="\${response.list.length + 1}">${m:rs('mtp-gem-messages', 'auth.webAuthnManage.availablePasskey')}<br>(${m:rs('mtp-gem-messages', 'auth.webAuthnManage.maxCount')}:&nbsp;\${response.registrationLimit})</th></tr>`)
							.append(rows);
					$('#noWebAuthnList').hide();
					$('#webAuthnListSection').show();
					$(".fixHeight").fixHeight();
					
				} else {
					$('#noWebAuthnList').show();
					$('#webAuthnListSection').hide();
					$(".fixHeight").fixHeight();
				}
				
				if (response.registrationLimit > response.list.length) {
					$("#webAuthnRegisterSection input").prop('disabled', false);
				} else {
					$("#webAuthnRegisterSection input").prop('disabled', true);
				}
			}
		});
	}

	$("#webAuthnRegisterSection input.register-wa").on("click", function() {
		register();
	});

	$('#webAuthnListSection')
			.on('click', '.deregister-wa', function() {
				deregister({ <%=DeregistrationCommand.PARAM_KEY_ID%>: $(this).attr('data-token-key') });
			})
			.on('click', '.rename-wa', function() {
				openKeyNameDialog($(this).attr('data-token-key'), $(this).attr('data-current-key-name'));
			});
	
	if (window.PublicKeyCredential) {
		$('#noWebAuthnRegister').hide();
		$('#webAuthnRegister').show();
		keyList();
	}

});
</script>

<%}%>
