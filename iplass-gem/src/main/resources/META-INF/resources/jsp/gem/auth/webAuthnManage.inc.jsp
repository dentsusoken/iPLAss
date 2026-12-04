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
<%@page import="org.iplass.mtp.impl.auth.authenticate.webauthn.WebAuthnKeyNameValidator"%>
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
<div id="webAuthnKeyNameDialog" class="mtp-jq-dialog" title="<c:out value="
	${m:rs('mtp-gem-messages', 'auth.webAuthnManage.keyNameDialogTitleRename' )}" />" style="display:none;">
<fieldset>
<div class="webAuthn-key-name-field">
<label for="webAuthnKeyName">
	<c:out value="${m:rs('mtp-gem-messages', 'auth.webAuthnManage.keyName')}" />
</label>
<input type="text" id="webAuthnKeyName" class="form-size-01 inpbr" style="width:220px;" />
</div>
<div id="webAuthnKeyNameError" class="error" style="display:none;"></div>
</fieldset>
</div>
<style type="text/css">
#webAuthnKeyNameDialog { text-align: left; }
#webAuthnKeyNameDialog fieldset { padding: 0 5px 5px; }
#webAuthnKeyNameDialog .webAuthn-key-name-field { display: flex; align-items: center; justify-content: center; gap: 8px; }
#webAuthnKeyNameDialog #webAuthnKeyNameError { margin-top: 5px; text-align: center; }
#webAuthnListSection .wa-key-name { word-break: break-all; overflow-wrap: anywhere; white-space: pre-wrap; }
</style>
<script>
$(function() {

	// 改名ダイアログ（登録済みパスキーのキー名のみを更新する）
	const keyNameToken = "${m:escJs(m:fixToken())}";
	const keyNameEditLabel = "${m:escJs(m:rs('mtp-gem-messages', 'auth.webAuthnManage.keyNameEdit'))}";
	let keyNameTargetKey = null;
	$('#webAuthnKeyNameDialog').dialog({
		autoOpen: false,
		modal: true,
		resizable: false,
		height: 'auto',
		width: 360,
		buttons: [{
			text: "${m:escJs(m:rs('mtp-gem-messages', 'auth.webAuthnManage.keyNameOk'))}",
			class: "dialog-csvdl-btn",
			click: function() {
				submitKeyName();
			}
		}, {
			text: "${m:escJs(m:rs('mtp-gem-messages', 'auth.webAuthnManage.keyNameCancel'))}",
			click: function() {
				$('#webAuthnKeyNameDialog').dialog('close');
			}
		}],
		close: function() {
			keyNameTargetKey = null;
		}
	});
	$('#webAuthnKeyNameDialog').on('dialogopen', function() {
		if (typeof adjustDialogLayer === 'function') {
			adjustDialogLayer($('.ui-widget-overlay'));
		}
		$('#webAuthnKeyName').trigger('focus');
	});
	function openKeyNameDialog(key, currentName) {
		keyNameTargetKey = key || null;
		$('#webAuthnKeyName').val(currentName || '');
		$('#webAuthnKeyNameError').text('').hide();
		$('#webAuthnKeyNameDialog').dialog('open');
	}

	function submitKeyName() {
		// サーバ側（WebAuthnKeyNameValidator）と同じ基準で事前チェックを行う
		const v = $('#webAuthnKeyName').val();
		// Java 21 の String.strip() が除去する空白に合わせる。
		// JS の trim() は NBSP 等も除去するため、サーバ側と判定がずれる。
		const normalizedName = v.replace(/^[\u0009-\u000D\u001C-\u0020\u1680\u2000-\u2006\u2008-\u200A\u2028\u2029\u205F\u3000]+|[\u0009-\u000D\u001C-\u0020\u1680\u2000-\u2006\u2008-\u200A\u2028\u2029\u205F\u3000]+$/g, '');
		if (Array.from(normalizedName).length > <%= WebAuthnKeyNameValidator.MAX_LENGTH %>) {
																	$('#webAuthnKeyNameError').text("${m:escJs(m:rs('mtp-gem-messages', 'auth.webAuthnManage.keyNameErrorMaxLength'))}").show();
			return;
		}
		$('#webAuthnKeyNameError').text('').hide();
		// 二重送信を防ぐため、リクエスト中はダイアログのボタンを無効化する
		$('#webAuthnKeyNameDialog').dialog('widget').find('.ui-dialog-buttonset button').prop('disabled', true);
		// 状態変更 API のため CSRF トークンを付与する（security.instructions.md §5）。
		// REST_JSON では body の JSON が paramMap を置き換えるため、_t は query ではなく body に含める
		// （application.jsp の RevokeApplicationCommand と同じ扱い）。
		webapiJson("<%=KeyNameUpdateCommand.WEBAPI_NAME%>", {
			type: "POST",
			cache: false,
			data: JSON.stringify({
				keyId: keyNameTargetKey,
				keyName: v,
				_t: keyNameToken
			}),
			success: function(response) {
				$('#webAuthnKeyNameDialog').dialog('close');
				// 次にダイアログを開いたときにボタンが使えるよう復活させる
				$('#webAuthnKeyNameDialog').dialog('widget').find('.ui-dialog-buttonset button').prop('disabled', false);
				keyList();
			},
			error: function(XMLHttpRequest) {
				// サーバ側の英語メッセージを表示せず、GEM のローカライズ済みエラー通知を利用する。
				alertErrMessage(XMLHttpRequest);
				$('#webAuthnKeyNameDialog').dialog('widget').find('.ui-dialog-buttonset button').prop('disabled', false);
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
					const webAuthnList = $('#webAuthnListSection table tbody');
					webAuthnList.empty();
					webAuthnList.append(`<tr><th class="section-data col1" rowspan="\${response.list.length + 1}">${m:rs('mtp-gem-messages', 'auth.webAuthnManage.availablePasskey')}<br>(${m:rs('mtp-gem-messages', 'auth.webAuthnManage.maxCount')}:&nbsp;\${response.registrationLimit})</th></tr>`);
					$.each(response.list, function(index, item) {
						let passkeyRow = `<tr><td class="section-data col1"><span class="wa-key-name"></span><br>
							${m:rs('mtp-gem-messages', 'auth.webAuthnManage.registrationDate')}&nbsp;\${dateUtil.format(item.startDate, dateUtil.getOutputDatetimeFormat())}`;
						if (item.lastLoginDate) {
							passkeyRow += `<br>${m:rs('mtp-gem-messages', 'auth.webAuthnManage.lastLoginDate')}&nbsp;\${dateUtil.format(item.lastLoginDate, dateUtil.getOutputDatetimeFormat())}`;
						}
						passkeyRow += `</td><td class="section-data col1"><input type="button" class="gr-btn rename-wa" name="rename"/>&nbsp;<input type="button" value="${m:rs('mtp-gem-messages', 'auth.webAuthnManage.delete')}" class="gr-btn deregister-wa" name="deregister"></td></tr >`;
						const passkeyRowEl = $(passkeyRow);
						// キー名はユーザー入力のため、HTML 文字列連結ではなく text() で挿入する
						passkeyRowEl.find('.wa-key-name').text(item.keyName || item.authenticatorDisplayName);
						passkeyRowEl.find('.deregister-wa').attr('data-token-key', item.key);
						passkeyRowEl.find('.rename-wa')
								.val(keyNameEditLabel)
								.attr('data-token-key', item.key)
								.attr('data-current-key-name', item.keyName || '');
						webAuthnList.append(passkeyRowEl);
					});
					
					$("#webAuthnListSection .deregister-wa").on("click", function() {
						const params = {
							keyId: $(this).attr("data-token-key")
						};
						deregister(params);
					});

					$("#webAuthnListSection .rename-wa").on("click", function() {
						openKeyNameDialog($(this).attr("data-token-key"), $(this).attr("data-current-key-name") || '');
					});
					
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
	
	if (window.PublicKeyCredential) {
		$('#noWebAuthnRegister').hide();
		$('#webAuthnRegister').show();
		keyList();
	}

});
</script>

<%}%>
